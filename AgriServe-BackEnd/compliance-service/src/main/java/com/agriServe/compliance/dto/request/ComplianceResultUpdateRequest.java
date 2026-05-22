package com.agriServe.compliance.dto.request;

import com.agriServe.compliance.entity.ComplianceRecord;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ComplianceResultUpdateRequest {

    @NotNull(message = "Result is required")
    private ComplianceRecord.ComplianceResult result;

    @Size(max = 5000, message = "Notes must not exceed 5000 characters")
    private String notes;
}
