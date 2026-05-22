package com.agriServe.training.dto.response;

import com.agriServe.training.entity.Participation;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ParticipationResponse {

    private Long id;
    private Long workshopId;
    private String workshopName;
    private Long farmerId;
    private String farmerName;
    private Participation.AttendanceStatus attendanceStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
