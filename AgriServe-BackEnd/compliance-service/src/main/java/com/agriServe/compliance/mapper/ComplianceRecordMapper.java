package com.agriServe.compliance.mapper;

import com.agriServe.compliance.dto.request.ComplianceRecordRequest;
import com.agriServe.compliance.dto.request.ComplianceResultUpdateRequest;
import com.agriServe.compliance.dto.response.ComplianceRecordResponse;
import com.agriServe.compliance.entity.ComplianceRecord;
import org.mapstruct.*;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ComplianceRecordMapper {

    ComplianceRecordResponse toResponse(ComplianceRecord entity);

    ComplianceRecord toEntity(ComplianceRecordRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "entityId", ignore = true)
    @Mapping(target = "type", ignore = true)
    void updateResultFromRequest(ComplianceResultUpdateRequest request, @MappingTarget ComplianceRecord entity);
}
