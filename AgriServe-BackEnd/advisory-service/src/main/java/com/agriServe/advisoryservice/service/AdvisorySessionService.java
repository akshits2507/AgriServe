package com.agriServe.advisoryservice.service;

import com.agriServe.advisoryservice.dto.AdvisorySessionRequest;
import com.agriServe.advisoryservice.dto.AdvisorySessionResponse;
import com.agriServe.advisoryservice.dto.OfficerSessionSummaryDto;
import com.agriServe.advisoryservice.entity.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdvisorySessionService {

    AdvisorySessionResponse createSession(AdvisorySessionRequest request, Long officerId);

    AdvisorySessionResponse getSessionById(Long sessionId, Long farmerIdFromJwt, String role);

    Page<AdvisorySessionResponse> getAllSessions(SessionStatus status, Pageable pageable);

    Page<AdvisorySessionResponse> getSessionsByFarmer(Long farmerId, Long farmerIdFromJwt,
                                                       String role, Pageable pageable);

    AdvisorySessionResponse updateSessionStatus(Long sessionId, SessionStatus newStatus);

    // Internal — used by Metrics and Report services
    AdvisorySessionResponse getSessionByIdInternal(Long sessionId);

    List<AdvisorySessionResponse> getAllSessionsInternal();

    OfficerSessionSummaryDto getOfficerSessionSummary(Long officerId);
}
