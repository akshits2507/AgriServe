package com.agriServe.advisoryservice.dto;

import com.agriServe.advisoryservice.entity.RequestStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdvisoryRequestResponse {

    private Long requestId;
    private Long farmerId;
    private String topic;
    private String description;
    private RequestStatus status;
    private LocalDateTime createdDate;
}
