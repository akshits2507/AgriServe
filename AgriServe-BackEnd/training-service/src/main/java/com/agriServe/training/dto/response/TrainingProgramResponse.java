package com.agriServe.training.dto.response;

import com.agriServe.training.entity.TrainingProgram;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TrainingProgramResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private TrainingProgram.ProgramStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
