package com.agriServe.compliance.dto.request;

import com.agriServe.compliance.entity.ComplianceRecord;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ComplianceRecordRequest {

    @NotNull(message = "Entity ID is required")
    private Long entityId;

    @NotNull(message = "Compliance type is required (ADVISORY or TRAINING)")
    private ComplianceRecord.ComplianceType type;

    private ComplianceRecord.ComplianceResult result;

    @Size(max = 5000, message = "Notes must not exceed 5000 characters")
    private String notes;

    @NotNull(message = "Date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
}
