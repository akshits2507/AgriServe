package com.agriServe.advisoryservice.mapper;

import com.agriServe.advisoryservice.dto.AdvisoryRequestDTO;
import com.agriServe.advisoryservice.dto.AdvisoryRequestResponse;
import com.agriServe.advisoryservice.entity.AdvisoryRequest;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AdvisoryRequestMapper {

    @Mapping(target = "requestId", ignore = true)
    @Mapping(target = "farmerId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    AdvisoryRequest toEntity(AdvisoryRequestDTO request);

    AdvisoryRequestResponse toResponse(AdvisoryRequest entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(AdvisoryRequestDTO request, @MappingTarget AdvisoryRequest entity);
}
