package com.fundadvisor.fund_api.catalogue;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Read-only view of the scheme catalogue that {@code fund-worker} loads from AMFI nightly.
 *
 * <p>{@code @Immutable} is the point of this class. {@code fund-worker} owns both the Flyway
 * migrations and the catalogue data; {@code fund-api} must never write a scheme row. Marking it
 * immutable makes Hibernate skip dirty-checking entirely and silently ignore any attempt to
 * flush a change, so the ownership rule is enforced by the mapping rather than by everyone
 * remembering it. Writes belong in exactly one service.
 *
 * <p>Only getters are generated — no {@code @Setter}, no {@code @Builder}. There is no legitimate
 * reason for this service to construct a Scheme.
 *
 * <p>Field-for-field agreement with V1 + V2 is mandatory: this service also runs
 * {@code ddl-auto: validate}, so a drift between the migrations and this class stops the
 * application at startup instead of failing later against a column that does not exist.
 */
@Entity
@Immutable
@Table(name = "schemes")
@Getter
public class Scheme {

    @Id
    @Column(name = "scheme_code")
    private Integer schemeCode;

    /** Display name: base name plus plan and option, as assembled by the loader. */
    @Column(name = "scheme_name", nullable = false)
    private String schemeName;

    /** AMFI's name with plan/option stripped. Joins a Direct scheme to its Regular twin. */
    @Column(name = "base_name", nullable = false)
    private String baseName;

    /** Null for ~39% of AMFI rows. Null means unknown, not absent. */
    @Enumerated(EnumType.STRING)
    @Column(name = "plan", length = 16)
    private Plan plan;

    @Column(name = "option_raw")
    private String optionRaw;

    @Enumerated(EnumType.STRING)
    @Column(name = "option_type", length = 16)
    private OptionType optionType;

    @Column(name = "fund_house")
    private String fundHouse;

    @Column(name = "category")
    private String category;

    @Column(name = "isin", length = 20)
    private String isin;

    @Column(name = "latest_nav", precision = 14, scale = 5)
    private BigDecimal latestNav;

    @Column(name = "latest_nav_date")
    private LocalDate latestNavDate;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Required by JPA. Nothing else should call it. */
    protected Scheme() {
    }
}
