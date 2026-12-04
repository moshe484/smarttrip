package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.SupplierResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class SupplierMapper {

    public Supplier toEntity(CreateSupplierRequest request, School school) {
        Supplier entity = new Supplier();
        entity.setSchool(school);
        entity.setCompanyName(request.companyName());
        entity.setSupplierType(request.supplierType());
        entity.setBusinessNumber(request.businessNumber());
        entity.setContactName(request.contactName());
        entity.setPhone(request.phone());
        entity.setEmail(request.email());
        entity.setAddress(request.address());
        entity.setWebsite(request.website());
        if (request.active() != null) entity.setActive(request.active());
        entity.setNotes(request.notes());
        return entity;
    }

    public void updateEntity(UpdateSupplierRequest request, Supplier entity) {
        entity.setCompanyName(request.companyName());
        entity.setSupplierType(request.supplierType());
        entity.setBusinessNumber(request.businessNumber());
        entity.setContactName(request.contactName());
        entity.setPhone(request.phone());
        entity.setEmail(request.email());
        entity.setAddress(request.address());
        entity.setWebsite(request.website());
        if (request.active() != null) entity.setActive(request.active());
        entity.setNotes(request.notes());
    }

    public SupplierResponse toResponse(Supplier entity) {
        if (entity == null) return null;
        return new SupplierResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            entity.getCompanyName(),
            entity.getSupplierType(),
            entity.getBusinessNumber(),
            entity.getContactName(),
            entity.getPhone(),
            entity.getEmail(),
            entity.getAddress(),
            entity.getWebsite(),
            entity.isActive(),
            entity.getNotes(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
