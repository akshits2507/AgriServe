package com.agriServe.metrics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One record per extension officer.
 * OfficerID is the natural business key — upsert semantics apply.
 */
@Entity
@Table(name = "officer_metrics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfficerMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Natural key — maps to User.userId (role = OFFICER) in Identity Service.
     * Unique constraint enforces one row per officer.
     */
    @Column(name = "officer_id", nullable = false, unique = true)
    private Long officerId;

    /**
     * Average rating across all advisory sessions conducted by this officer.
     * Null when no session feedback has been collected.
     */
    @Column(name = "avg_session_rating", precision = 4, scale = 2)
    private BigDecimal avgSessionRating;

    /**
     * Average rating across all workshops conducted by this officer.
     * Null when no workshop feedback has been collected.
     */
    @Column(name = "avg_workshop_rating", precision = 4, scale = 2)
    private BigDecimal avgWorkshopRating;

    /** Total number of advisory sessions conducted by this officer. */
    @Column(name = "total_sessions", nullable = false)
    private Integer totalSessions;

    /** Total number of workshops conducted by this officer. */
    @Column(name = "total_workshops", nullable = false)
    private Integer totalWorkshops;

    @Column(name = "last_calculated_date", nullable = false)
    private LocalDate lastCalculatedDate;
}
