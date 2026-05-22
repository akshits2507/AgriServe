package com.agriServe.training.mapper;

import com.agriServe.training.dto.response.WorkshopFeedbackResponse;
import com.agriServe.training.entity.WorkshopFeedback;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WorkshopFeedbackMapper {

    @Mapping(source = "workshop.id", target = "workshopId")
    WorkshopFeedbackResponse toResponse(WorkshopFeedback entity);
}
