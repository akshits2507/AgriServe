package com.agriServe.advisoryservice.mapper;

import com.agriServe.advisoryservice.dto.SessionFeedbackRequest;
import com.agriServe.advisoryservice.dto.SessionFeedbackResponse;
import com.agriServe.advisoryservice.entity.SessionFeedback;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface SessionFeedbackMapper {

    @Mapping(target = "feedbackId", ignore = true)
    @Mapping(target = "sessionId", ignore = true)
    @Mapping(target = "farmerId", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    SessionFeedback toEntity(SessionFeedbackRequest request);

    SessionFeedbackResponse toResponse(SessionFeedback entity);
}
