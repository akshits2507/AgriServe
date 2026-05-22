package com.agriServe.metrics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Participant count returned by
 * GET /api/v1/internal/training/programs/{programId}/participants/count
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParticipantCountDto {
    private Long programId;
    private Integer totalParticipants;
}
