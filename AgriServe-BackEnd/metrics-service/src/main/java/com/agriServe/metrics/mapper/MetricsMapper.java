package com.agriServe.metrics.mapper;

import com.agriServe.metrics.dto.OfficerMetricResponse;
import com.agriServe.metrics.dto.ProgramMetricResponse;
import com.agriServe.metrics.entity.OfficerMetric;
import com.agriServe.metrics.entity.ProgramMetric;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MetricsMapper {

    ProgramMetricResponse toProgramMetricResponse(ProgramMetric entity);

    List<ProgramMetricResponse> toProgramMetricResponseList(List<ProgramMetric> entities);

    OfficerMetricResponse toOfficerMetricResponse(OfficerMetric entity);

    List<OfficerMetricResponse> toOfficerMetricResponseList(List<OfficerMetric> entities);
}
