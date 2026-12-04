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
public class EventBusService {
    private final SchoolAccessService access;
    private final EventBusRepository repo;
    private final EventBusMapper mapper;
    private final SchoolEventRepository eventRepo;
    private final SupplierRepository supplierRepo;

    public EventBusService(SchoolAccessService access, EventBusRepository repo, EventBusMapper mapper, SchoolEventRepository eventRepo, SupplierRepository supplierRepo) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
        this.eventRepo = eventRepo;
        this.supplierRepo = supplierRepo;
    }

    public EventBusResponse create(Long schoolId, Long eventId, CreateEventBusRequest request) {
        School school = access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.TRIP_COORDINATOR, Role.SOCIAL_COORDINATOR);
        access.validate(request);
        SchoolEvent event = access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        Supplier supplier = request.supplierId() == null ? null : access.require(supplierRepo.findByIdAndSchool_Id(request.supplierId(),schoolId));
        
        access.check(!repo.existsBySchool_IdAndEvent_IdAndBusNumber(schoolId,eventId,request.busNumber()), "מספר אוטובוס קיים");
        var entity = mapper.toEntity(request, school, event, supplier);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public EventBusResponse update(Long schoolId, Long id, UpdateEventBusRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.TRIP_COORDINATOR, Role.SOCIAL_COORDINATOR);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));
        Supplier supplier = request.supplierId() == null ? null : access.require(supplierRepo.findByIdAndSchool_Id(request.supplierId(),schoolId));
        access.check(!repo.existsBySchool_IdAndEvent_IdAndBusNumberAndIdNot(schoolId,entity.getEvent().getId(),request.busNumber(),id), "מספר אוטובוס קיים");
        mapper.updateEntity(request, entity, supplier);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public EventBusResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<EventBusResponse> list(Long schoolId, Long eventId) {
        access.read(schoolId);
        access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        return repo.findBySchool_IdAndEvent_IdOrderByBusNumberAsc(schoolId,eventId).stream().map(mapper::toResponse).toList();
    }

}
