package com.agriServe.compliance.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AuditRequest {

    @NotBlank(message = "Audit scope is required")
    @Size(max = 255, message = "Scope must not exceed 255 characters")
    private String scope;

    /**
     * Optional — ignored by the service. The auditor's userId from the JWT token
     * is always used as the officerId to prevent impersonation.
     * Kept for backward compatibility with clients that still send it.
     */
    private Long officerId;

    @Size(max = 5000, message = "Findings must not exceed 5000 characters")
    private String findings;

    @NotNull(message = "Date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
}
