package com.agriServe.advisoryservice.mapper;

import com.agriServe.advisoryservice.dto.AdvisorySessionRequest;
import com.agriServe.advisoryservice.dto.AdvisorySessionResponse;
import com.agriServe.advisoryservice.entity.AdvisorySession;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AdvisorySessionMapper {

    @Mapping(target = "content", ignore = true)
    @Mapping(target = "sessionId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "officerId", ignore = true)
    @Mapping(target = "farmerId", ignore = true)
    AdvisorySession toEntity(AdvisorySessionRequest request);

    @Mapping(source = "content.contentId", target = "contentId")
    @Mapping(source = "content.title", target = "contentTitle")
    AdvisorySessionResponse toResponse(AdvisorySession entity);
}
