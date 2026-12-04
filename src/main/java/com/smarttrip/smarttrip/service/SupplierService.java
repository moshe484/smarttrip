package com.smarttrip.smarttrip.service;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.enums.*;
import com.smarttrip.smarttrip.repository.*;
import com.smarttrip.smarttrip.mapper.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.validation.Validator;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;

@Service
@Transactional
public class SupplierService {
    private final SchoolAccessService access;
    private final SupplierRepository repo;
    private final SupplierMapper mapper;

    public SupplierService(SchoolAccessService access, SupplierRepository repo, SupplierMapper mapper) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
    }

    public SupplierResponse create(Long schoolId, CreateSupplierRequest request) {
        School school = access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.SECRETARY);
        access.validate(request);
        

        
        
        var entity = mapper.toEntity(request, school);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public SupplierResponse update(Long schoolId, Long id, UpdateSupplierRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.SECRETARY);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));

        
        mapper.updateEntity(request, entity);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public SupplierResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<SupplierResponse> list(Long schoolId) {
        access.read(schoolId);
        
        return repo.findBySchool_IdOrderByCompanyNameAsc(schoolId).stream().map(mapper::toResponse).toList();
    }

}
