package com.agriServe.advisoryservice.controller;

import com.agriServe.advisoryservice.dto.AdvisorySessionRequest;
import com.agriServe.advisoryservice.dto.AdvisorySessionResponse;
import com.agriServe.advisoryservice.dto.ApiResponse;
import com.agriServe.advisoryservice.entity.SessionStatus;
import com.agriServe.advisoryservice.service.AdvisorySessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/advisory/sessions")
@RequiredArgsConstructor
@Slf4j
public class AdvisorySessionController {

    private final AdvisorySessionService sessionService;

    /**
     * POST /api/v1/advisory/sessions
     * OFFICER only — creates an advisory session.
     * Enforces 1:1 with AdvisoryRequest (409 if session already exists).
     * officerId comes from JWT, farmerId is resolved from the request.
     */
    @PostMapping
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<ApiResponse<AdvisorySessionResponse>> createSession(
            @Valid @RequestBody AdvisorySessionRequest request,
            HttpServletRequest httpRequest) {

        Long officerId = (Long) httpRequest.getAttribute("userId");
        AdvisorySessionResponse response = sessionService.createSession(request, officerId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Advisory session created successfully."));
    }

    /**
     * GET /api/v1/advisory/sessions/{sessionId}
     * FARMER: only their own session. Others: any.
     */
    @GetMapping("/{sessionId}")
    @PreAuthorize("hasAnyRole('FARMER','OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<AdvisorySessionResponse>> getSessionById(
            @PathVariable Long sessionId,
            HttpServletRequest httpRequest) {

        Long farmerIdFromJwt = (Long) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");
        AdvisorySessionResponse response = sessionService.getSessionById(sessionId, farmerIdFromJwt, role);
        return ResponseEntity.ok(ApiResponse.success(response, "Advisory session retrieved."));
    }

    /**
     * GET /api/v1/advisory/sessions?status=&page=&size=&sort=
     * OFFICER, MANAGER, ADMIN, COMPLIANCE, AUDITOR — all sessions.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<Page<AdvisorySessionResponse>>> getAllSessions(
            @RequestParam(required = false) SessionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "sessionDate,desc") String sort) {

        Pageable pageable = buildPageable(page, size, sort);
        Page<AdvisorySessionResponse> result = sessionService.getAllSessions(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Advisory sessions retrieved."));
    }

    /**
     * GET /api/v1/advisory/sessions/farmer/{farmerId}
     * FARMER: only their own. OFFICER/others: any.
     */
    @GetMapping("/farmer/{farmerId}")
    @PreAuthorize("hasAnyRole('FARMER','OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<Page<AdvisorySessionResponse>>> getSessionsByFarmer(
            @PathVariable Long farmerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "sessionDate,desc") String sort,
            HttpServletRequest httpRequest) {

        Long farmerIdFromJwt = (Long) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");
        Pageable pageable = buildPageable(page, size, sort);
        Page<AdvisorySessionResponse> result =
                sessionService.getSessionsByFarmer(farmerId, farmerIdFromJwt, role, pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Sessions for farmer retrieved."));
    }

    /**
     * PUT /api/v1/advisory/sessions/{sessionId}/status?status=
     * OFFICER, MANAGER, ADMIN only — moves session through lifecycle.
     * Triggers SESSION_FEEDBACK notification when status = COMPLETED.
     */
    @PutMapping("/{sessionId}/status")
    @PreAuthorize("hasAnyRole('OFFICER','MANAGER','ADMIN')")
    public ResponseEntity<ApiResponse<AdvisorySessionResponse>> updateSessionStatus(
            @PathVariable Long sessionId,
            @RequestParam SessionStatus status) {

        AdvisorySessionResponse response = sessionService.updateSessionStatus(sessionId, status);
        return ResponseEntity.ok(ApiResponse.success(response, "Advisory session status updated."));
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Pageable buildPageable(int page, int size, String sort) {
        String[] sortParts = sort.split(",");
        Sort.Direction direction = sortParts.length > 1 && "asc".equalsIgnoreCase(sortParts[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, sortParts[0]));
    }
}
