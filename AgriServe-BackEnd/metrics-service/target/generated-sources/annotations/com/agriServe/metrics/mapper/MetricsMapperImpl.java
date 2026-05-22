package com.agriServe.metrics.mapper;

import com.agriServe.metrics.dto.OfficerMetricResponse;
import com.agriServe.metrics.dto.ProgramMetricResponse;
import com.agriServe.metrics.entity.OfficerMetric;
import com.agriServe.metrics.entity.ProgramMetric;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-21T10:49:02+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.2 (Oracle Corporation)"
)
@Component
public class MetricsMapperImpl implements MetricsMapper {

    @Override
    public ProgramMetricResponse toProgramMetricResponse(ProgramMetric entity) {
        if ( entity == null ) {
            return null;
        }

        ProgramMetricResponse.ProgramMetricResponseBuilder programMetricResponse = ProgramMetricResponse.builder();

        programMetricResponse.id( entity.getId() );
        programMetricResponse.programId( entity.getProgramId() );
        programMetricResponse.avgWorkshopRating( entity.getAvgWorkshopRating() );
        programMetricResponse.totalParticipants( entity.getTotalParticipants() );
        programMetricResponse.completedWorkshopCount( entity.getCompletedWorkshopCount() );
        programMetricResponse.totalFeedbackCount( entity.getTotalFeedbackCount() );
        programMetricResponse.lastCalculatedDate( entity.getLastCalculatedDate() );

        return programMetricResponse.build();
    }

    @Override
    public List<ProgramMetricResponse> toProgramMetricResponseList(List<ProgramMetric> entities) {
        if ( entities == null ) {
            return null;
        }

        List<ProgramMetricResponse> list = new ArrayList<ProgramMetricResponse>( entities.size() );
        for ( ProgramMetric programMetric : entities ) {
            list.add( toProgramMetricResponse( programMetric ) );
        }

        return list;
    }

    @Override
    public OfficerMetricResponse toOfficerMetricResponse(OfficerMetric entity) {
        if ( entity == null ) {
            return null;
        }

        OfficerMetricResponse.OfficerMetricResponseBuilder officerMetricResponse = OfficerMetricResponse.builder();

        officerMetricResponse.id( entity.getId() );
        officerMetricResponse.officerId( entity.getOfficerId() );
        officerMetricResponse.avgSessionRating( entity.getAvgSessionRating() );
        officerMetricResponse.avgWorkshopRating( entity.getAvgWorkshopRating() );
        officerMetricResponse.totalSessions( entity.getTotalSessions() );
        officerMetricResponse.totalWorkshops( entity.getTotalWorkshops() );
        officerMetricResponse.lastCalculatedDate( entity.getLastCalculatedDate() );

        return officerMetricResponse.build();
    }

    @Override
    public List<OfficerMetricResponse> toOfficerMetricResponseList(List<OfficerMetric> entities) {
        if ( entities == null ) {
            return null;
        }

        List<OfficerMetricResponse> list = new ArrayList<OfficerMetricResponse>( entities.size() );
        for ( OfficerMetric officerMetric : entities ) {
            list.add( toOfficerMetricResponse( officerMetric ) );
        }

        return list;
    }
}
