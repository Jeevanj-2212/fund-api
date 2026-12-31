package com.fundadvisor.fund_api.catalogue;

/**
 * Growth or IDCW. Duplicated from {@code fund-worker} for the same reason as {@link Plan}.
 *
 * <p>Why the API exposes it at all: an IDCW scheme pays money out periodically, which drops
 * its NAV, so its NAV series understates total return. A caller comparing an IDCW fund with a
 * Growth fund is comparing two different things, and the response has to let them see that.
 */
public enum OptionType {
    GROWTH,
    IDCW,
    OTHER
}
