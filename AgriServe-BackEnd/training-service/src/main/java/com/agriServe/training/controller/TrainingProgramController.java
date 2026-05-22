package com.agriServe.training.controller;

import com.agriServe.training.dto.request.TrainingProgramRequest;
import com.agriServe.training.dto.response.ApiResponse;
import com.agriServe.training.dto.response.TrainingProgramResponse;
import com.agriServe.training.service.TrainingProgramService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/training/programs")
@RequiredArgsConstructor
@Slf4j
public class TrainingProgramController {

    private final TrainingProgramService programService;

    /**
     * POST /api/v1/training/programs
     * MANAGER only — create a new training program.
     */
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<TrainingProgramResponse>> createProgram(
            @Valid @RequestBody TrainingProgramRequest request) {
        TrainingProgramResponse response = programService.createProgram(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Training program created successfully"));
    }

    /**
     * GET /api/v1/training/programs
     * All authenticated users may list programs (AUDITOR: read-only by design).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'OFFICER', 'FARMER', 'ADMIN', 'AUDITOR', 'COMPLIANCE')")
    public ResponseEntity<ApiResponse<Page<TrainingProgramResponse>>> getAllPrograms(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        Page<TrainingProgramResponse> page = programService.getAllPrograms(pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * GET /api/v1/training/programs/{id}
     * All authenticated users.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'OFFICER', 'FARMER', 'ADMIN', 'AUDITOR', 'COMPLIANCE')")
    public ResponseEntity<ApiResponse<TrainingProgramResponse>> getProgramById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(programService.getProgramById(id)));
    }

    /**
     * PUT /api/v1/training/programs/{id}
     * MANAGER only — AUDITOR must be blocked from any write.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<TrainingProgramResponse>> updateProgram(
            @PathVariable Long id,
            @Valid @RequestBody TrainingProgramRequest request) {
        TrainingProgramResponse response = programService.updateProgram(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Training program updated successfully"));
    }

    /**
     * DELETE /api/v1/training/programs/{id}
     * ADMIN only.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteProgram(@PathVariable Long id) {
        programService.deleteProgram(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Training program deleted successfully"));
    }
}
