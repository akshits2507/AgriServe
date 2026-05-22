package com.agriServe.training.dto.request;

import com.agriServe.training.entity.Participation;
import lombok.Data;

@Data
public class ParticipationRequest {
    // farmerId is extracted from JWT — not accepted in request body for FARMER role
    // For OFFICER updating attendance status only:
    private Participation.AttendanceStatus attendanceStatus;
}
