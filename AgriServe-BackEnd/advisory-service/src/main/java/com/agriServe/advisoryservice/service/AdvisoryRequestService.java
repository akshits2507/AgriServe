package com.agriServe.advisoryservice.service;

import com.agriServe.advisoryservice.dto.AdvisoryRequestDTO;
import com.agriServe.advisoryservice.dto.AdvisoryRequestResponse;
import com.agriServe.advisoryservice.entity.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdvisoryRequestService {

    AdvisoryRequestResponse createRequest(AdvisoryRequestDTO request, Long userId);

    AdvisoryRequestResponse getRequestById(Long requestId, Long userId, String role);

    Page<AdvisoryRequestResponse> getAllRequests(RequestStatus status, Pageable pageable);

    Page<AdvisoryRequestResponse> getRequestsByFarmer(Long farmerId, Long userId,
                                                       String role, Pageable pageable);

    AdvisoryRequestResponse cancelRequest(Long requestId, Long cancelledByUserId);
}
