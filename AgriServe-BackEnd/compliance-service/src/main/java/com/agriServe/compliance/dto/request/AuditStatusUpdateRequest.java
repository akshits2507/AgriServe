package com.agriServe.compliance.dto.request;

import com.agriServe.compliance.entity.Audit;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AuditStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private Audit.AuditStatus status;

    @Size(max = 5000, message = "Findings must not exceed 5000 characters")
    private String findings;
}
