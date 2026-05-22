package com.agriServe.advisoryservice.repository;

import com.agriServe.advisoryservice.entity.AdvisoryRequest;
import com.agriServe.advisoryservice.entity.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdvisoryRequestRepository extends JpaRepository<AdvisoryRequest, Long> {

    Page<AdvisoryRequest> findByFarmerId(Long farmerId, Pageable pageable);

    Page<AdvisoryRequest> findByStatus(RequestStatus status, Pageable pageable);

    Page<AdvisoryRequest> findByFarmerIdAndStatus(Long farmerId, RequestStatus status, Pageable pageable);

    boolean existsByFarmerIdAndStatus(Long farmerId, RequestStatus status);
}
