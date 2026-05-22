package com.agriServe.advisoryservice.controller;

import com.agriServe.advisoryservice.dto.AdvisoryRequestDTO;
import com.agriServe.advisoryservice.dto.AdvisoryRequestResponse;
import com.agriServe.advisoryservice.dto.ApiResponse;
import com.agriServe.advisoryservice.entity.RequestStatus;
import com.agriServe.advisoryservice.service.AdvisoryRequestService;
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
@RequestMapping("/api/advisory/requests")
@RequiredArgsConstructor
@Slf4j
public class AdvisoryRequestController {

    private final AdvisoryRequestService requestService;

    /**
     * POST /api/v1/advisory/requests
     * FARMER only — creates their own advisory request.
     * farmerID is taken from JWT claims (userId for FARMER role), not the request body.
     */
    @PostMapping
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<AdvisoryRequestResponse>> createRequest(
            @Valid @RequestBody AdvisoryRequestDTO dto,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("userId");
        AdvisoryRequestResponse response = requestService.createRequest(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Advisory request created successfully."));
    }

    /**
     * GET /api/v1/advisory/requests/{requestId}
     * FARMER: only their own. OFFICER/MANAGER/ADMIN/COMPLIANCE/AUDITOR: any.
     */
    @GetMapping("/{requestId}")
    @PreAuthorize("hasAnyRole('FARMER','OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<AdvisoryRequestResponse>> getRequestById(
            @PathVariable Long requestId,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");
        AdvisoryRequestResponse response = requestService.getRequestById(requestId, userId, role);
        return ResponseEntity.ok(ApiResponse.success(response, "Advisory request retrieved."));
    }

    /**
     * GET /api/v1/advisory/requests?status=&page=&size=&sort=
     * OFFICER, MANAGER, ADMIN, COMPLIANCE, AUDITOR — view all.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<Page<AdvisoryRequestResponse>>> getAllRequests(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdDate,desc") String sort) {

        Pageable pageable = buildPageable(page, size, sort);
        Page<AdvisoryRequestResponse> result = requestService.getAllRequests(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Advisory requests retrieved."));
    }

    /**
     * GET /api/v1/advisory/requests/farmer/{farmerId}?page=&size=&sort=
     * FARMER: only their own. OFFICER/MANAGER/ADMIN/COMPLIANCE/AUDITOR: any.
     */
    @GetMapping("/farmer/{farmerId}")
    @PreAuthorize("hasAnyRole('FARMER','OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<Page<AdvisoryRequestResponse>>> getRequestsByFarmer(
            @PathVariable Long farmerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdDate,desc") String sort,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");
        Pageable pageable = buildPageable(page, size, sort);
        Page<AdvisoryRequestResponse> result =
                requestService.getRequestsByFarmer(farmerId, userId, role, pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Advisory requests for farmer retrieved."));
    }

    /**
     * PUT /api/v1/advisory/requests/{requestId}/cancel
     * OFFICER, ADMIN only — cancel a request and its linked session.
     */
    @PutMapping("/{requestId}/cancel")
    @PreAuthorize("hasAnyRole('OFFICER','ADMIN')")
    public ResponseEntity<ApiResponse<AdvisoryRequestResponse>> cancelRequest(
            @PathVariable Long requestId,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("userId");
        AdvisoryRequestResponse response = requestService.cancelRequest(requestId, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Advisory request cancelled."));
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Pageable buildPageable(int page, int size, String sort) {
        String[] sortParts = sort.split(",");
        Sort.Direction direction = sortParts.length > 1 && "asc".equalsIgnoreCase(sortParts[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, sortParts[0]));
    }
}
