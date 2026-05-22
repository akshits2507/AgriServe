package com.agriServe.training.dto.response;

import com.agriServe.training.entity.Workshop;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkshopSummary {
    private Long workshopId;
    private Long programId;
    private Long officerId;
    private String location;
    private LocalDate date;
    private Workshop.WorkshopStatus status;
    private Long totalRegistered;
    private Long totalAttended;
    private Double avgFeedbackRating;
    private Long feedbackCount;
}
