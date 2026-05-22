package com.agriServe.compliance.service.impl;

import com.agriServe.compliance.client.AuditLogClient;
import com.agriServe.compliance.dto.request.AuditRequest;
import com.agriServe.compliance.dto.request.AuditStatusUpdateRequest;
import com.agriServe.compliance.dto.response.AuditResponse;
import com.agriServe.compliance.entity.Audit;
import com.agriServe.compliance.exception.ResourceNotFoundException;
import com.agriServe.compliance.mapper.AuditMapper;
import com.agriServe.compliance.repository.AuditRepository;
import com.agriServe.compliance.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditServiceImpl implements AuditService {

    private final AuditRepository auditRepository;
    private final AuditMapper auditMapper;
    private final AuditLogClient auditLogClient;

    @Override
    @Transactional
    public AuditResponse createAudit(AuditRequest request, Long principalUserId) {
        // officerId is always taken from the JWT principal — prevents impersonation.
        // If the frontend sends officerId we ignore it; the auditor's own userId is authoritative.
        Long officerId = principalUserId;

        Audit audit = Audit.builder()
                .officerId(officerId)
                .scope(request.getScope())
                .findings(request.getFindings())
                .date(request.getDate())
                .status(Audit.AuditStatus.OPEN)
                .build();

        Audit saved = auditRepository.save(audit);
        log.info("Created Audit id={} with scope={} by officerId={}",
                saved.getId(), saved.getScope(), saved.getOfficerId());

        // Audit logging is non-fatal — a failure here must not roll back the saved audit
        try {
            auditLogClient.log(saved.getOfficerId(), "AUDIT_CREATED",
                    "Audit/" + saved.getId(),
                    "scope=" + saved.getScope() + ", date=" + saved.getDate());
        } catch (Exception e) {
            log.warn("Audit log write failed for auditId={}: {}", saved.getId(), e.getMessage());
        }

        return auditMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditResponse getAuditById(Long id) {
        return auditMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditResponse> getAllAudits(Pageable pageable) {
        return auditRepository.findAll(pageable).map(auditMapper::toResponse);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<AuditResponse> getAuditsByStatus(Audit.AuditStatus status, Pageable pageable) {
        return auditRepository.findByStatus(status, pageable).map(auditMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditResponse> getAuditsByOfficer(Long officerId, Pageable pageable) {
        return auditRepository.findByOfficerId(officerId, pageable).map(auditMapper::toResponse);
    }

    @Override
    @Transactional
    public AuditResponse updateAudit(Long id, AuditRequest request, Long principalUserId) {
        Audit audit = findOrThrow(id);
        if (request.getScope() != null) audit.setScope(request.getScope());
        if (request.getFindings() != null) audit.setFindings(request.getFindings());
        if (request.getDate() != null) audit.setDate(request.getDate());
        Audit saved = auditRepository.save(audit);
        log.info("Updated Audit id={} scope={} date={}", saved.getId(), saved.getScope(), saved.getDate());
        auditLogClient.log(principalUserId, "AUDIT_UPDATED",
                "Audit/" + saved.getId(),
                "scope=" + saved.getScope() + ", date=" + saved.getDate());
        return auditMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public AuditResponse updateStatus(Long id, AuditStatusUpdateRequest request) {
        Audit audit = findOrThrow(id);
        auditMapper.updateStatusFromRequest(request, audit);
        Audit saved = auditRepository.save(audit);
        log.info("Updated Audit id={} status={}", saved.getId(), saved.getStatus());
        auditLogClient.log(saved.getOfficerId(), "AUDIT_STATUS_UPDATED",
                "Audit/" + saved.getId(),
                "newStatus=" + saved.getStatus());
        return auditMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteAudit(Long id) {
        Audit audit = findOrThrow(id);
        Long officerId = audit.getOfficerId();
        auditRepository.delete(audit);
        log.info("Deleted Audit id={}", id);
        auditLogClient.log(officerId, "AUDIT_DELETED",
                "Audit/" + id, null);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Audit findOrThrow(Long id) {
        return auditRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Audit", id));
    }
}
