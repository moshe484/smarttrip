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
public class EventParticipantService {
    private final SchoolAccessService access;
    private final EventParticipantRepository repo;
    private final EventParticipantMapper mapper;
    private final SchoolEventRepository eventRepo;
    private final ClassRoomRepository classRoomRepo;

    public EventParticipantService(SchoolAccessService access, EventParticipantRepository repo, EventParticipantMapper mapper, SchoolEventRepository eventRepo, ClassRoomRepository classRoomRepo) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
        this.eventRepo = eventRepo;
        this.classRoomRepo = classRoomRepo;
    }

    public EventParticipantResponse create(Long schoolId, Long eventId, CreateEventParticipantRequest request) {
        School school = access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.TRIP_COORDINATOR, Role.SOCIAL_COORDINATOR);
        access.validate(request);
        SchoolEvent event = access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        ClassRoom classRoom = request.classRoomId() == null ? null : access.require(classRoomRepo.findByIdAndSchool_Id(request.classRoomId(),schoolId));
        
        access.check(!repo.existsBySchool_IdAndEvent_IdAndClassRoom_Id(schoolId,eventId,classRoom.getId()), "כיתה כבר משויכת");
        var entity = mapper.toEntity(request, school, event, classRoom);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public EventParticipantResponse update(Long schoolId, Long id, UpdateEventParticipantRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.TRIP_COORDINATOR, Role.SOCIAL_COORDINATOR);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));
        ClassRoom classRoom = request.classRoomId() == null ? null : access.require(classRoomRepo.findByIdAndSchool_Id(request.classRoomId(),schoolId));
        access.check(Objects.equals(entity.getClassRoom().getId(),classRoom.getId()) || !repo.existsBySchool_IdAndEvent_IdAndClassRoom_Id(schoolId,entity.getEvent().getId(),classRoom.getId()), "כיתה כבר משויכת");
        mapper.updateEntity(request, entity, classRoom);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public EventParticipantResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<EventParticipantResponse> list(Long schoolId, Long eventId) {
        access.read(schoolId);
        access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        return repo.findBySchool_IdAndEvent_IdOrderByIdAsc(schoolId,eventId).stream().map(mapper::toResponse).toList();
    }

}
