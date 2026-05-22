package com.agriServe.metrics.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfficerMetricResponse {

    private Long id;
    private Long officerId;
    private BigDecimal avgSessionRating;
    private BigDecimal avgWorkshopRating;
    private Integer totalSessions;
    private Integer totalWorkshops;
    private LocalDate lastCalculatedDate;
}
