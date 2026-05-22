package com.agriServe.training.dto.response;

import com.agriServe.training.entity.Workshop;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class WorkshopResponse {

    private Long id;
    private Long programId;
    private String programTitle;
    private Long officerId;
    private String officerName;   // enriched from identity-service
    private String workshopName;
    private String location;
    private LocalDate date;
    private Workshop.WorkshopStatus status;
    private Boolean metricsCalculated;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
