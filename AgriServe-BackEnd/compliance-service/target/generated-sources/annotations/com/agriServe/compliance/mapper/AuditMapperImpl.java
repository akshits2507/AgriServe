package com.agriServe.compliance.mapper;

import com.agriServe.compliance.dto.request.AuditStatusUpdateRequest;
import com.agriServe.compliance.dto.response.AuditResponse;
import com.agriServe.compliance.entity.Audit;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-21T10:47:39+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.2 (Oracle Corporation)"
)
@Component
public class AuditMapperImpl implements AuditMapper {

    @Override
    public AuditResponse toResponse(Audit entity) {
        if ( entity == null ) {
            return null;
        }

        AuditResponse auditResponse = new AuditResponse();

        auditResponse.setId( entity.getId() );
        auditResponse.setOfficerId( entity.getOfficerId() );
        auditResponse.setScope( entity.getScope() );
        auditResponse.setFindings( entity.getFindings() );
        auditResponse.setDate( entity.getDate() );
        auditResponse.setStatus( entity.getStatus() );
        auditResponse.setCreatedAt( entity.getCreatedAt() );
        auditResponse.setUpdatedAt( entity.getUpdatedAt() );

        return auditResponse;
    }

    @Override
    public void updateStatusFromRequest(AuditStatusUpdateRequest request, Audit entity) {
        if ( request == null ) {
            return;
        }

        if ( request.getFindings() != null ) {
            entity.setFindings( request.getFindings() );
        }
        if ( request.getStatus() != null ) {
            entity.setStatus( request.getStatus() );
        }
    }
}
