package com.agriServe.metrics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * Workshop feedback summary returned by
 * GET /api/v1/internal/training/workshops/{workshopId}/feedback/summary
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkshopFeedbackSummaryDto {
    private Long workshopId;
    private BigDecimal avgRating;     // null when no feedback recorded yet
    private Integer feedbackCount;
}
