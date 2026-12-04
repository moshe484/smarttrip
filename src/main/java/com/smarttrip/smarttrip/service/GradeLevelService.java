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
public class GradeLevelService {
    private final SchoolAccessService access;
    private final GradeLevelRepository repo;
    private final GradeLevelMapper mapper;

    public GradeLevelService(SchoolAccessService access, GradeLevelRepository repo, GradeLevelMapper mapper) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
    }

    public GradeLevelResponse create(Long schoolId, CreateGradeLevelRequest request) {
        School school = access.write(schoolId, Role.SCHOOL_ADMIN);
        access.validate(request);
        

        
        access.check(!repo.existsBySchool_IdAndGradeNumber(schoolId, request.gradeNumber()), "שכבה קיימת");
        var entity = mapper.toEntity(request, school);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public GradeLevelResponse update(Long schoolId, Long id, UpdateGradeLevelRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));

        access.check(!repo.existsBySchool_IdAndGradeNumberAndIdNot(schoolId, request.gradeNumber(), id), "שכבה קיימת");
        mapper.updateEntity(request, entity);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public GradeLevelResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<GradeLevelResponse> list(Long schoolId) {
        access.read(schoolId);
        
        return repo.findBySchool_IdOrderByGradeNumberAsc(schoolId).stream().map(mapper::toResponse).toList();
    }

}
