package com.agriServe.training.mapper;

import com.agriServe.training.dto.request.TrainingProgramRequest;
import com.agriServe.training.dto.response.TrainingProgramResponse;
import com.agriServe.training.entity.TrainingProgram;
import org.mapstruct.*;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TrainingProgramMapper {

    TrainingProgramResponse toResponse(TrainingProgram entity);

    TrainingProgram toEntity(TrainingProgramRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(TrainingProgramRequest request, @MappingTarget TrainingProgram entity);
}
