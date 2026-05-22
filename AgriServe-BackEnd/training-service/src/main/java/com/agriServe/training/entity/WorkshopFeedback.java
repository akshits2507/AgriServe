package com.agriServe.training.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "workshop_feedbacks",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_feedback_workshop_farmer",
        columnNames = {"workshop_id", "farmer_id"}
    )
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkshopFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Workshop workshop;

    /**
     * Stores the userId from JWT — used as farmer identifier for self-access enforcement.
     */
    @Column(name = "farmer_id", nullable = false)
    private Long farmerId;

    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
