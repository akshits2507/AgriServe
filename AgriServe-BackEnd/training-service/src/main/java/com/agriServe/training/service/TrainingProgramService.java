package com.agriServe.training.service;

import com.agriServe.training.dto.request.TrainingProgramRequest;
import com.agriServe.training.dto.response.TrainingProgramResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TrainingProgramService {

    TrainingProgramResponse createProgram(TrainingProgramRequest request);

    TrainingProgramResponse getProgramById(Long id);

    Page<TrainingProgramResponse> getAllPrograms(Pageable pageable);

    TrainingProgramResponse updateProgram(Long id, TrainingProgramRequest request);

    void deleteProgram(Long id);
}
