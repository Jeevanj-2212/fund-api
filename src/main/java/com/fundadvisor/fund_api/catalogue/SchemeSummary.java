package com.fundadvisor.fund_api.catalogue;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One search result, exactly as {@code docs/API_CONTRACT.md} §1 specifies it.
 *
 * <p>A separate type from {@link Scheme} on purpose. The entity carries {@code optionRaw},
 * {@code isin} and {@code updatedAt}, which are internal; returning the entity directly would
 * leak every future column into a frozen public contract the moment someone adds one. The
 * contract is frozen, so the type that serves it is written down rather than inferred.
 *
 * <p>Note the component is {@code option}, not {@code optionType} — the JSON field name is part
 * of the frozen contract, and renaming it would be an {@code /api/v2}, not an edit.
 *
 * <p>{@code plan} and {@code option} are nullable. Roughly 39% of AMFI rows publish neither, and
 * the API reports that as {@code null} rather than guessing. A caller that needs the
 * Direct-vs-Regular comparison can see from the response whether it is available for this fund.
 *
 * <p>{@code latestNav} is {@code BigDecimal}, serialized by Jackson as a JSON number with its
 * stored scale. It is money; it never becomes a double.
 */
public record SchemeSummary(
        Integer schemeCode,
        String baseName,
        Plan plan,
        OptionType option,
        String fundHouse,
        String category,
        BigDecimal latestNav,
        LocalDate latestNavDate
) {
    static SchemeSummary from(Scheme s) {
        return new SchemeSummary(
                s.getSchemeCode(),
                s.getBaseName(),
                s.getPlan(),
                s.getOptionType(),
                s.getFundHouse(),
                s.getCategory(),
                s.getLatestNav(),
                s.getLatestNavDate()
        );
    }
}
