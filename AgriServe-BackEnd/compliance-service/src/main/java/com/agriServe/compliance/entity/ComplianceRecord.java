package com.agriServe.compliance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "compliance_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * References SessionID (if type = ADVISORY) or WorkshopID (if type = TRAINING).
     * This is a logical foreign key — no DB-level FK constraint since the referenced
     * entity lives in a different microservice's schema.
     */
    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ComplianceType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ComplianceResult result = ComplianceResult.UNDER_REVIEW;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private LocalDate date;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── Enums ──────────────────────────────────────────────────────────────

    public enum ComplianceType {
        ADVISORY,
        TRAINING,
        WORKSHOP
    }

    public enum ComplianceResult {
        IN_COMPLIANCE,
        NON_COMPLIANCE,
        UNDER_REVIEW
    }
}
