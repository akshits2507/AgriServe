package com.agriServe.advisoryservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "advisory_session")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdvisorySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "request_id", nullable = false, unique = true)
    private Long requestId;

    @Column(name = "officer_id", nullable = false)
    private Long officerId;

    @Column(name = "farmer_id", nullable = false)
    private Long farmerId;

    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id", nullable = true)
    private AdvisoryContent content;

    @Column(name = "session_date")
    private LocalDateTime sessionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SessionStatus status = SessionStatus.SCHEDULED;
}
