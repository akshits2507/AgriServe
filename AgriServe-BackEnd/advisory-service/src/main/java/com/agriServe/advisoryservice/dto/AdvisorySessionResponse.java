package com.agriServe.advisoryservice.dto;

import com.agriServe.advisoryservice.entity.SessionStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdvisorySessionResponse {

    private Long sessionId;
    private Long requestId;
    private Long officerId;
    private Long farmerId;
    private Long contentId;
    private String contentTitle;
    private LocalDateTime sessionDate;
    private SessionStatus status;
}
