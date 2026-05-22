package com.agriServe.compliance.service;

import com.agriServe.compliance.dto.request.AuditRequest;
import com.agriServe.compliance.dto.request.AuditStatusUpdateRequest;
import com.agriServe.compliance.dto.response.AuditResponse;
import com.agriServe.compliance.entity.Audit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditService {

    /**
     * Create an audit with specified scope (ADVISORY, TRAINING, or WORKSHOP).
     * officerId in the request must match the JWT principal's userId to prevent impersonation.
     */
    AuditResponse createAudit(AuditRequest request, Long principalUserId);

    AuditResponse getAuditById(Long id);

    Page<AuditResponse> getAllAudits(Pageable pageable);


    Page<AuditResponse> getAuditsByStatus(Audit.AuditStatus status, Pageable pageable);

    Page<AuditResponse> getAuditsByOfficer(Long officerId, Pageable pageable);

    AuditResponse updateStatus(Long id, AuditStatusUpdateRequest request);

    AuditResponse updateAudit(Long id, AuditRequest request, Long principalUserId);

    void deleteAudit(Long id);
}
