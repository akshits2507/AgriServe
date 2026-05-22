package com.agriServe.metrics.repository;

import com.agriServe.metrics.entity.OfficerMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OfficerMetricRepository extends JpaRepository<OfficerMetric, Long> {

    Optional<OfficerMetric> findByOfficerId(Long officerId);
}
