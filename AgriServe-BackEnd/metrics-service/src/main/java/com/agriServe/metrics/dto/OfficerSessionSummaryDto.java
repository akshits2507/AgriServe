package com.agriServe.metrics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Officer session summary returned by
 * GET /api/v1/internal/advisory/officers/{officerId}/sessions/summary
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OfficerSessionSummaryDto {
    private Long officerId;
    private Double avgRating;
    private Long totalSessions;
}
