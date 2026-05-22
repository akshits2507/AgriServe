package com.agriServe.advisoryservice.mapper;

import com.agriServe.advisoryservice.dto.AdvisoryContentResponse;
import com.agriServe.advisoryservice.entity.AdvisoryContent;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AdvisoryContentMapper {

    AdvisoryContentResponse toResponse(AdvisoryContent entity);
}
