package com.agriServe.training.mapper;

import com.agriServe.training.dto.response.ParticipationResponse;
import com.agriServe.training.entity.Participation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ParticipationMapper {

    @Mapping(source = "workshop.id", target = "workshopId")
    @Mapping(source = "workshop.name", target = "workshopName")
    ParticipationResponse toResponse(Participation entity);
}
