package com.agriServe.advisoryservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdvisorySessionRequest {

    @NotNull(message = "Request ID is required")
    private Long requestId;

    /** Optional content ID — may be null */
    private Long contentId;

    @NotNull(message = "Session date is required")
    private LocalDateTime sessionDate;
}
