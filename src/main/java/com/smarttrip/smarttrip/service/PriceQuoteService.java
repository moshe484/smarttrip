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
public class PriceQuoteService {
    private final SchoolAccessService access;
    private final PriceQuoteRepository repo;
    private final PriceQuoteMapper mapper;
    private final SchoolEventRepository eventRepo;
    private final SupplierRepository supplierRepo;
    private final EventExpenseRepository expenses;

    public PriceQuoteService(SchoolAccessService access, PriceQuoteRepository repo, PriceQuoteMapper mapper, SchoolEventRepository eventRepo, SupplierRepository supplierRepo, EventExpenseRepository expenses) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
        this.eventRepo = eventRepo;
        this.supplierRepo = supplierRepo;
        this.expenses = expenses;
    }

    public PriceQuoteResponse create(Long schoolId, Long eventId, CreatePriceQuoteRequest request) {
        School school = access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.SECRETARY);
        access.validate(request);
        SchoolEvent event = access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        Supplier supplier = request.supplierId() == null ? null : access.require(supplierRepo.findByIdAndSchool_Id(request.supplierId(),schoolId));
        
        
        var entity = mapper.toEntity(request, school, event, supplier);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public PriceQuoteResponse update(Long schoolId, Long id, UpdatePriceQuoteRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.SECRETARY);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));
        Supplier supplier = request.supplierId() == null ? null : access.require(supplierRepo.findByIdAndSchool_Id(request.supplierId(),schoolId));
        access.check(!expenses.existsBySchool_IdAndQuote_Id(schoolId,id), "הצעה מקושרת להוצאה");
        mapper.updateEntity(request, entity, supplier);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public PriceQuoteResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<PriceQuoteResponse> list(Long schoolId, Long eventId) {
        access.read(schoolId);
        access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        return repo.findBySchool_IdAndEvent_IdOrderByQuoteDateDesc(schoolId,eventId).stream().map(mapper::toResponse).toList();
    }

}
