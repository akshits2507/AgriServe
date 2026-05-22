package com.agriServe.training.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkshopFeedbackResponse {

    private Long id;
    private Long workshopId;
    private Long farmerId;
    private Integer rating;
    private String comments;
    private LocalDateTime createdAt;
}
