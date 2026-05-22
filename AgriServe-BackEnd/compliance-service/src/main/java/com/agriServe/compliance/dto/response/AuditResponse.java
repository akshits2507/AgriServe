package com.agriServe.compliance.dto.response;

import com.agriServe.compliance.entity.Audit;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AuditResponse {

    private Long id;
    private Long officerId;
    private String scope;
    private String findings;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private Audit.AuditStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
