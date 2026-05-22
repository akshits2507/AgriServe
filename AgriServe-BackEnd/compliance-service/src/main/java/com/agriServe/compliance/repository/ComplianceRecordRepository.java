package com.agriServe.compliance.repository;

import com.agriServe.compliance.entity.ComplianceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplianceRecordRepository extends JpaRepository<ComplianceRecord, Long> {

    Page<ComplianceRecord> findByType(ComplianceRecord.ComplianceType type, Pageable pageable);

    Page<ComplianceRecord> findByResult(ComplianceRecord.ComplianceResult result, Pageable pageable);

    Page<ComplianceRecord> findByTypeAndResult(
            ComplianceRecord.ComplianceType type,
            ComplianceRecord.ComplianceResult result,
            Pageable pageable);

    List<ComplianceRecord> findByEntityIdAndType(Long entityId, ComplianceRecord.ComplianceType type);
}
