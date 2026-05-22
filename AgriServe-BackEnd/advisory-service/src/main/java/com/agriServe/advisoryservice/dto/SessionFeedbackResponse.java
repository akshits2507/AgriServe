package com.agriServe.advisoryservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SessionFeedbackResponse {

    private Long feedbackId;
    private Long sessionId;
    private Long farmerId;
    private Integer rating;
    private String comments;
    private LocalDateTime createdDate;
}
