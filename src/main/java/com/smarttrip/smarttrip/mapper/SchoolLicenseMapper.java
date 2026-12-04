package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.SchoolLicenseResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class SchoolLicenseMapper {

    public SchoolLicense toEntity(CreateSchoolLicenseRequest request, School school) {
        SchoolLicense entity = new SchoolLicense();
        entity.setSchool(school);
        entity.setLicenseType(request.licenseType());
        entity.setStatus(request.status());
        entity.setStartAt(request.startAt());
        entity.setEndAt(request.endAt());
        entity.setMaxUsers(request.maxUsers());
        entity.setMonthlyPrice(request.monthlyPrice());
        entity.setNotes(request.notes());
        return entity;
    }

    public void updateEntity(UpdateSchoolLicenseRequest request, SchoolLicense entity) {
        entity.setLicenseType(request.licenseType());
        entity.setStatus(request.status());
        entity.setStartAt(request.startAt());
        entity.setEndAt(request.endAt());
        entity.setMaxUsers(request.maxUsers());
        entity.setMonthlyPrice(request.monthlyPrice());
        entity.setNotes(request.notes());
    }

    public SchoolLicenseResponse toResponse(SchoolLicense entity) {
        if (entity == null) return null;
        return new SchoolLicenseResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            entity.getLicenseType(),
            entity.getStatus(),
            entity.getStartAt(),
            entity.getEndAt(),
            entity.getMaxUsers(),
            entity.getMonthlyPrice(),
            entity.getNotes(),
            entity.isValid(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
