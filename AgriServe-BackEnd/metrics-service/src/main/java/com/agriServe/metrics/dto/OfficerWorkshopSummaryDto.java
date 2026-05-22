package com.agriServe.metrics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * Officer workshop summary returned by
 * GET /api/v1/internal/training/officers/{officerId}/workshops/summary
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OfficerWorkshopSummaryDto {
    private Long officerId;
    private BigDecimal avgRating;       // null when no workshop feedback yet
    private Integer totalWorkshops;
}
