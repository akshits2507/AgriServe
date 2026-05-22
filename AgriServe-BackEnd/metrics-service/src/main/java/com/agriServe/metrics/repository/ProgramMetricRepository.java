package com.agriServe.metrics.repository;

import com.agriServe.metrics.entity.ProgramMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProgramMetricRepository extends JpaRepository<ProgramMetric, Long> {

    Optional<ProgramMetric> findByProgramId(Long programId);
}
