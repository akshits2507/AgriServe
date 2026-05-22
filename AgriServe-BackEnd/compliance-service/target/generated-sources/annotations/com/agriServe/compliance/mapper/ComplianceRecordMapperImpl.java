package com.agriServe.compliance.mapper;

import com.agriServe.compliance.dto.request.ComplianceRecordRequest;
import com.agriServe.compliance.dto.request.ComplianceResultUpdateRequest;
import com.agriServe.compliance.dto.response.ComplianceRecordResponse;
import com.agriServe.compliance.entity.ComplianceRecord;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-21T10:47:40+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.2 (Oracle Corporation)"
)
@Component
public class ComplianceRecordMapperImpl implements ComplianceRecordMapper {

    @Override
    public ComplianceRecordResponse toResponse(ComplianceRecord entity) {
        if ( entity == null ) {
            return null;
        }

        ComplianceRecordResponse complianceRecordResponse = new ComplianceRecordResponse();

        complianceRecordResponse.setId( entity.getId() );
        complianceRecordResponse.setEntityId( entity.getEntityId() );
        complianceRecordResponse.setType( entity.getType() );
        complianceRecordResponse.setResult( entity.getResult() );
        complianceRecordResponse.setNotes( entity.getNotes() );
        complianceRecordResponse.setDate( entity.getDate() );
        complianceRecordResponse.setCreatedAt( entity.getCreatedAt() );
        complianceRecordResponse.setUpdatedAt( entity.getUpdatedAt() );

        return complianceRecordResponse;
    }

    @Override
    public ComplianceRecord toEntity(ComplianceRecordRequest request) {
        if ( request == null ) {
            return null;
        }

        ComplianceRecord.ComplianceRecordBuilder complianceRecord = ComplianceRecord.builder();

        complianceRecord.entityId( request.getEntityId() );
        complianceRecord.type( request.getType() );
        complianceRecord.result( request.getResult() );
        complianceRecord.notes( request.getNotes() );
        complianceRecord.date( request.getDate() );

        return complianceRecord.build();
    }

    @Override
    public void updateResultFromRequest(ComplianceResultUpdateRequest request, ComplianceRecord entity) {
        if ( request == null ) {
            return;
        }

        if ( request.getResult() != null ) {
            entity.setResult( request.getResult() );
        }
        if ( request.getNotes() != null ) {
            entity.setNotes( request.getNotes() );
        }
    }
}
