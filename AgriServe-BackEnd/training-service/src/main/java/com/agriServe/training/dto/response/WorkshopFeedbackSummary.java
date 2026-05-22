package com.agriServe.training.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkshopFeedbackSummary {
    private Long workshopId;
    private Double avgRating;
    private Long feedbackCount;
}
