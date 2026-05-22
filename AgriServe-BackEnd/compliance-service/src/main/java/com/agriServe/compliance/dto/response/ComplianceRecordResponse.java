package com.agriServe.compliance.dto.response;

import com.agriServe.compliance.entity.ComplianceRecord;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ComplianceRecordResponse {

    private Long id;
    private Long entityId;
    private ComplianceRecord.ComplianceType type;
    private ComplianceRecord.ComplianceResult result;
    private String notes;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
