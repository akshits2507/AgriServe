package com.agriServe.compliance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "audits")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The Auditor (User with Role=AUDITOR) who conducted this audit.
     * Logical FK to Identity Service — no DB-level constraint across schemas.
     */
    @Column(name = "officer_id", nullable = false)
    private Long officerId;

    @Column(nullable = false, length = 255)
    private String scope;

    @Column(columnDefinition = "TEXT")
    private String findings;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AuditStatus status = AuditStatus.OPEN;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── Enums ──────────────────────────────────────────────────────────────────

    public enum AuditStatus {
        OPEN,
        CLOSED,
        ESCALATED,
        CANCELLED
    }
}
