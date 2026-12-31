package com.fundadvisor.fund_api.catalogue;

/**
 * Direct or Regular.
 *
 * <p><strong>Duplicated from {@code fund-worker} on purpose.</strong> The two services are
 * separate repositories with no shared jar, so a shared enum would mean publishing a
 * {@code fund-contracts} artifact to a registry. That is a real cost and is not paid yet.
 * The duplication is recorded in {@code docs/API_CONTRACT.md}; it is a known trade-off, not
 * an oversight.
 *
 * <p>No parsing logic here. {@code fund-worker} owns normalising AMFI's raw strings; this
 * service only reads what was already normalised and stored.
 */
public enum Plan {
    DIRECT,
    REGULAR
}
