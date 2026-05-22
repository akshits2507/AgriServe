package com.agriServe.compliance.mapper;

import com.agriServe.compliance.dto.request.AuditStatusUpdateRequest;
import com.agriServe.compliance.dto.response.AuditResponse;
import com.agriServe.compliance.entity.Audit;
import org.mapstruct.*;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AuditMapper {

    AuditResponse toResponse(Audit entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "scope", ignore = true)
    @Mapping(target = "officerId", ignore = true)
    @Mapping(target = "date", ignore = true)
    void updateStatusFromRequest(AuditStatusUpdateRequest request, @MappingTarget Audit entity);
}
