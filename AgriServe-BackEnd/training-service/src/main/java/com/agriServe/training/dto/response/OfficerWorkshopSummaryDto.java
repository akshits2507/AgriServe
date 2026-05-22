package com.agriServe.training.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfficerWorkshopSummaryDto {
    private Long officerId;
    private Long totalWorkshops;
    private Double avgRating;
}
