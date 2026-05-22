package com.agriServe.metrics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One record per training program.
 * ProgramID is the natural business key — upsert semantics apply.
 */
@Entity
@Table(name = "program_metrics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgramMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Natural key — maps to TrainingProgram.programId in Training Service.
     * Unique constraint enforces one row per program.
     */
    @Column(name = "program_id", nullable = false, unique = true)
    private Long programId;

    /**
     * Average rating across all workshops belonging to this program.
     * Null when no feedback has been collected yet.
     */
    @Column(name = "avg_workshop_rating", precision = 4, scale = 2)
    private BigDecimal avgWorkshopRating;

    /**
     * Total distinct participants registered across all workshops in the program.
     */
    @Column(name = "total_participants", nullable = false)
    private Integer totalParticipants;

    /**
     * Number of COMPLETED workshops included in the last metric calculation.
     */
    @Column(name = "completed_workshop_count", nullable = false)
    @Builder.Default
    private Integer completedWorkshopCount = 0;

    /**
     * Running total of (avgRating × feedbackCount) across all calculated workshops.
     * Used for incremental weighted-average merging without re-fetching old workshops.
     */
    @Column(name = "total_rating_sum", precision = 12, scale = 4)
    @Builder.Default
    private BigDecimal totalRatingSum = BigDecimal.ZERO;

    /**
     * Running total of feedback count across all calculated workshops.
     * Used together with totalRatingSum to derive avgWorkshopRating.
     */
    @Column(name = "total_feedback_count", nullable = false)
    @Builder.Default
    private Integer totalFeedbackCount = 0;

    @Column(name = "last_calculated_date", nullable = false)
    private LocalDate lastCalculatedDate;
}
