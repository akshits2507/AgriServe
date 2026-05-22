package com.agriServe.advisoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfficerSessionSummaryDto {
    private Long officerId;
    private Long totalSessions;
    private Double avgRating;
}
