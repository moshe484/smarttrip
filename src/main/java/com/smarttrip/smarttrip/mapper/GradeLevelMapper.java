package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.GradeLevelResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class GradeLevelMapper {

    public GradeLevel toEntity(CreateGradeLevelRequest request, School school) {
        GradeLevel entity = new GradeLevel();
        entity.setSchool(school);
        entity.setGradeNumber(request.gradeNumber());
        entity.setName(request.name());
        if (request.active() != null) entity.setActive(request.active());
        return entity;
    }

    public void updateEntity(UpdateGradeLevelRequest request, GradeLevel entity) {
        entity.setGradeNumber(request.gradeNumber());
        entity.setName(request.name());
        if (request.active() != null) entity.setActive(request.active());
    }

    public GradeLevelResponse toResponse(GradeLevel entity) {
        if (entity == null) return null;
        return new GradeLevelResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            entity.getGradeNumber(),
            entity.getName(),
            entity.isActive(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
