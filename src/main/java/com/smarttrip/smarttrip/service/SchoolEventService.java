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
public class SchoolEventService {
    private final SchoolAccessService access;
    private final SchoolEventRepository repo;
    private final SchoolEventMapper mapper;
    private final AppUserRepository coordinatorRepo;
    private final EventExpenseRepository expenses;

    public SchoolEventService(SchoolAccessService access, SchoolEventRepository repo, SchoolEventMapper mapper, AppUserRepository coordinatorRepo, EventExpenseRepository expenses) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
        this.coordinatorRepo = coordinatorRepo;
        this.expenses = expenses;
    }

    public SchoolEventResponse create(Long schoolId, CreateSchoolEventRequest request) {
        School school = access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL);
        access.validate(request);
        
        AppUser coordinator = request.coordinatorId() == null ? null : access.require(coordinatorRepo.findByIdAndSchool_Id(request.coordinatorId(),schoolId));
        AppUser createdBy = access.actor(); if (createdBy.getRole() == Role.SUPER_ADMIN) createdBy = null;
        
        var entity = mapper.toEntity(request, school, createdBy, coordinator);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public SchoolEventResponse update(Long schoolId, Long id, UpdateSchoolEventRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));
        AppUser coordinator = request.coordinatorId() == null ? null : access.require(coordinatorRepo.findByIdAndSchool_Id(request.coordinatorId(),schoolId));
        access.check(request.approvedBudget().compareTo(expenses.sumApprovedEventExpenses(schoolId,id)) >= 0, "תקציב נמוך מהתחייבויות");
        mapper.updateEntity(request, entity, coordinator);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public SchoolEventResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<SchoolEventResponse> list(Long schoolId) {
        access.read(schoolId);
        
        return repo.findBySchool_IdOrderByStartAtAsc(schoolId).stream().map(mapper::toResponse).toList();
    }

}
