package com.fundadvisor.fund_api.catalogue;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Scheme-name search. The only reachable way into the 14,573-row catalogue, because a user knows
 * "parag parikh flexi" and not {@code 122639}.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SchemeSearchService {

    /** Frozen in the API contract: "At most 20 results." */
    static final int MAX_RESULTS = 20;

    private final SchemeRepository schemeRepository;

    @Transactional(readOnly = true)
    public List<SchemeSummary> search(String q) {
        String pattern = toLikePattern(q.strip());

        List<Scheme> hits = schemeRepository.searchByName(pattern, PageRequest.of(0, MAX_RESULTS));

        // Logged at debug, not info: this is the hottest endpoint in the system and one line per
        // search at info level is noise. The query text is a fund name, not a secret.
        log.debug("Scheme search q='{}' matched {} (capped at {})", q, hits.size(), MAX_RESULTS);

        return hits.stream().map(SchemeSummary::from).toList();
    }

    /**
     * Wraps the query in {@code %...%} after neutralising the characters SQL LIKE treats as
     * wildcards.
     *
     * <p>Without this, {@code %} means "match anything" and {@code _} means "match one
     * character", so a search for {@code "100%"} would return the entire catalogue and a search
     * for {@code "a_b"} would match "aab". That is not an injection — the value is still a bound
     * parameter — it is a <em>correctness</em> bug: the user typed a literal character and the
     * database read it as a wildcard.
     *
     * <p>The backslash itself is escaped first, otherwise escaping {@code %} would produce a
     * dangling escape. The repository query declares {@code ESCAPE '\'} to match.
     */
    static String toLikePattern(String q) {
        String escaped = q.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
