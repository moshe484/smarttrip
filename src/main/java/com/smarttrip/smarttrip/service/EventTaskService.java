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
public class EventTaskService {
    private final SchoolAccessService access;
    private final EventTaskRepository repo;
    private final EventTaskMapper mapper;
    private final SchoolEventRepository eventRepo;
    private final AppUserRepository assignedToRepo;

    public EventTaskService(SchoolAccessService access, EventTaskRepository repo, EventTaskMapper mapper, SchoolEventRepository eventRepo, AppUserRepository assignedToRepo) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
        this.eventRepo = eventRepo;
        this.assignedToRepo = assignedToRepo;
    }

    public EventTaskResponse create(Long schoolId, Long eventId, CreateEventTaskRequest request) {
        School school = access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.TRIP_COORDINATOR, Role.SOCIAL_COORDINATOR);
        access.validate(request);
        SchoolEvent event = access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        AppUser assignedTo = request.assignedToId() == null ? null : access.require(assignedToRepo.findByIdAndSchool_Id(request.assignedToId(),schoolId));
        
        
        var entity = mapper.toEntity(request, school, event, assignedTo);
        entity.setCompletedAt(entity.getStatus()==TaskStatus.COMPLETED ? LocalDateTime.now() : null);
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public EventTaskResponse update(Long schoolId, Long id, UpdateEventTaskRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.TRIP_COORDINATOR, Role.SOCIAL_COORDINATOR);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));
        AppUser assignedTo = request.assignedToId() == null ? null : access.require(assignedToRepo.findByIdAndSchool_Id(request.assignedToId(),schoolId));
        
        mapper.updateEntity(request, entity, assignedTo);
        entity.setCompletedAt(entity.getStatus()==TaskStatus.COMPLETED ? LocalDateTime.now() : null);
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public EventTaskResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<EventTaskResponse> list(Long schoolId, Long eventId) {
        access.read(schoolId);
        access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        return repo.findBySchool_IdAndEvent_IdOrderByDueAtAsc(schoolId,eventId).stream().map(mapper::toResponse).toList();
    }

}
