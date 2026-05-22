package com.agriServe.metrics.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgramMetricResponse {

    private Long id;
    private Long programId;
    private BigDecimal avgWorkshopRating;
    private Integer totalParticipants;
    private Integer completedWorkshopCount;
    private Integer totalFeedbackCount;
    private LocalDate lastCalculatedDate;
}
