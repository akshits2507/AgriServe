package com.agriServe.compliance.service;

import com.agriServe.compliance.dto.request.ComplianceRecordRequest;
import com.agriServe.compliance.dto.request.ComplianceResultUpdateRequest;
import com.agriServe.compliance.dto.response.ComplianceRecordResponse;
import com.agriServe.compliance.entity.ComplianceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ComplianceService {

    ComplianceRecordResponse createRecord(ComplianceRecordRequest request, Long principalUserId);

    ComplianceRecordResponse getRecordById(Long id);

    Page<ComplianceRecordResponse> getAllRecords(Pageable pageable);

    Page<ComplianceRecordResponse> getRecordsByType(ComplianceRecord.ComplianceType type, Pageable pageable);

    Page<ComplianceRecordResponse> getRecordsByResult(ComplianceRecord.ComplianceResult result, Pageable pageable);

    Page<ComplianceRecordResponse> getRecordsByTypeAndResult(
            ComplianceRecord.ComplianceType type,
            ComplianceRecord.ComplianceResult result,
            Pageable pageable);

    ComplianceRecordResponse updateResult(Long id, ComplianceResultUpdateRequest request, Long principalUserId);

    void deleteRecord(Long id, Long principalUserId);
}
