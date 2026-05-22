package com.agriServe.training.mapper;

import com.agriServe.training.dto.request.WorkshopRequest;
import com.agriServe.training.dto.response.WorkshopResponse;
import com.agriServe.training.entity.Workshop;
import org.mapstruct.*;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface WorkshopMapper {

    @Mapping(source = "program.id", target = "programId")
    @Mapping(source = "program.title", target = "programTitle")
    @Mapping(source = "name", target = "workshopName")
    WorkshopResponse toResponse(Workshop entity);

    @Mapping(target = "program", ignore = true)
    @Mapping(target = "participations", ignore = true)
    @Mapping(target = "feedbacks", ignore = true)
    Workshop toEntity(WorkshopRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "program", ignore = true)
    @Mapping(target = "participations", ignore = true)
    @Mapping(target = "feedbacks", ignore = true)
    void updateEntityFromRequest(WorkshopRequest request, @MappingTarget Workshop entity);
}
