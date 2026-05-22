package com.agriServe.compliance.service.impl;

import com.agriServe.compliance.client.AuditLogClient;
import com.agriServe.compliance.client.EntityValidationClient;
import com.agriServe.compliance.dto.request.ComplianceRecordRequest;
import com.agriServe.compliance.dto.request.ComplianceResultUpdateRequest;
import com.agriServe.compliance.dto.response.ComplianceRecordResponse;
import com.agriServe.compliance.entity.ComplianceRecord;
import com.agriServe.compliance.exception.ResourceNotFoundException;
import com.agriServe.compliance.mapper.ComplianceRecordMapper;
import com.agriServe.compliance.repository.ComplianceRecordRepository;
import com.agriServe.compliance.service.ComplianceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComplianceServiceImpl implements ComplianceService {

    private final ComplianceRecordRepository recordRepository;
    private final ComplianceRecordMapper recordMapper;
    private final EntityValidationClient entityValidationClient;
    private final AuditLogClient auditLogClient;

    @Override
    @Transactional
    public ComplianceRecordResponse createRecord(ComplianceRecordRequest request, Long principalUserId) {
        log.info("Creating compliance record for type={} entityId={}", request.getType(), request.getEntityId());
        entityValidationClient.validateEntity(request.getType().name(), request.getEntityId());
        ComplianceRecord record = recordMapper.toEntity(request);
        if (record.getResult() == null) {
            record.setResult(ComplianceRecord.ComplianceResult.UNDER_REVIEW);
        }
        ComplianceRecord saved = recordRepository.save(record);
        log.info("Created ComplianceRecord id={} type={} entityId={}", saved.getId(), saved.getType(), saved.getEntityId());
        auditLogClient.log(principalUserId, "COMPLIANCE_RECORD_CREATED",
                "ComplianceRecord/" + saved.getId(),
                "type=" + saved.getType() + ", entityId=" + saved.getEntityId());
        return recordMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplianceRecordResponse getRecordById(Long id) {
        return recordMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplianceRecordResponse> getAllRecords(Pageable pageable) {
        return recordRepository.findAll(pageable).map(recordMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplianceRecordResponse> getRecordsByType(ComplianceRecord.ComplianceType type, Pageable pageable) {
        return recordRepository.findByType(type, pageable).map(recordMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplianceRecordResponse> getRecordsByResult(ComplianceRecord.ComplianceResult result, Pageable pageable) {
        return recordRepository.findByResult(result, pageable).map(recordMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplianceRecordResponse> getRecordsByTypeAndResult(
            ComplianceRecord.ComplianceType type,
            ComplianceRecord.ComplianceResult result,
            Pageable pageable) {
        return recordRepository.findByTypeAndResult(type, result, pageable).map(recordMapper::toResponse);
    }

    @Override
    @Transactional
    public ComplianceRecordResponse updateResult(Long id, ComplianceResultUpdateRequest request, Long principalUserId) {
        ComplianceRecord record = findOrThrow(id);
        recordMapper.updateResultFromRequest(request, record);
        ComplianceRecord saved = recordRepository.save(record);
        log.info("Updated ComplianceRecord id={} result={}", saved.getId(), saved.getResult());
        auditLogClient.log(principalUserId, "COMPLIANCE_RESULT_UPDATED",
                "ComplianceRecord/" + saved.getId(),
                "newResult=" + saved.getResult());
        return recordMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteRecord(Long id, Long principalUserId) {
        ComplianceRecord record = findOrThrow(id);
        recordRepository.delete(record);
        log.info("Deleted ComplianceRecord id={}", id);
        auditLogClient.log(principalUserId, "COMPLIANCE_RECORD_DELETED",
                "ComplianceRecord/" + id, null);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private ComplianceRecord findOrThrow(Long id) {
        return recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ComplianceRecord", id));
    }
}
