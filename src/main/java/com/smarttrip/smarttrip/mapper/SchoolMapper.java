package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.SchoolResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class SchoolMapper {

    public School toEntity(CreateSchoolRequest request) {
        School entity = new School();
        entity.setName(request.name());
        entity.setSchoolCode(request.schoolCode());
        entity.setCity(request.city());
        entity.setAddress(request.address());
        entity.setPhone(request.phone());
        entity.setEmail(request.email());
        entity.setPrincipalName(request.principalName());
        if (request.active() != null) entity.setActive(request.active());
        return entity;
    }

    public void updateEntity(UpdateSchoolRequest request, School entity) {
        entity.setName(request.name());
        entity.setSchoolCode(request.schoolCode());
        entity.setCity(request.city());
        entity.setAddress(request.address());
        entity.setPhone(request.phone());
        entity.setEmail(request.email());
        entity.setPrincipalName(request.principalName());
        if (request.active() != null) entity.setActive(request.active());
    }

    public SchoolResponse toResponse(School entity) {
        if (entity == null) return null;
        return new SchoolResponse(
            entity.getId(),
            entity.getName(),
            entity.getSchoolCode(),
            entity.getCity(),
            entity.getAddress(),
            entity.getPhone(),
            entity.getEmail(),
            entity.getPrincipalName(),
            entity.isActive(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
