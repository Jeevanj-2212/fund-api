package com.fundadvisor.fund_api.catalogue;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SchemeRepository extends JpaRepository<Scheme, Integer> {

    /**
     * Case-insensitive substring search over the display name.
     *
     * <p><strong>The pattern is built by the caller, not here</strong>, because the wildcards
     * have to be escaped before they are wrapped — see
     * {@link SchemeSearchService#toLikePattern(String)}. A caller searching for "100%" must not
     * have that {@code %} behave as "match anything".
     *
     * <p><strong>This is a sequential scan and that is accepted.</strong> V1 created
     * {@code idx_schemes_name ON schemes (lower(scheme_name))}, but a B-tree cannot serve a
     * leading-wildcard {@code LIKE '%...%'} — an index orders by prefix, and this query has no
     * known prefix. Over 14,573 rows the scan costs a few milliseconds, so the honest answer is
     * that the index helps a prefix search and not this one. If the catalogue grew by two orders
     * of magnitude the fix would be a {@code pg_trgm} GIN index, which was deliberately cut from
     * the plan on 2026-12-07 as premature.
     *
     * <p>Ordering is explicit so results are stable between identical calls. Grouping by
     * {@code baseName} puts a fund's four variants together, and because the enum is stored as
     * text, DIRECT sorts before REGULAR — the cheaper plan is shown first, which is the point of
     * the whole project.
     */
    @Query("""
            SELECT s FROM Scheme s
            WHERE LOWER(s.schemeName) LIKE LOWER(:pattern) ESCAPE '\\'
            ORDER BY s.baseName ASC, s.plan ASC, s.optionType ASC, s.schemeCode ASC
            """)
    List<Scheme> searchByName(@Param("pattern") String pattern, Pageable limit);
}
