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
public class EventExpenseService {
    private final SchoolAccessService access;
    private final EventExpenseRepository repo;
    private final EventExpenseMapper mapper;
    private final SchoolEventRepository eventRepo;
    private final SupplierRepository supplierRepo;
    private final PriceQuoteRepository quoteRepo;
    private final PaymentRepository payments;

    public EventExpenseService(SchoolAccessService access, EventExpenseRepository repo, EventExpenseMapper mapper, SchoolEventRepository eventRepo, SupplierRepository supplierRepo, PriceQuoteRepository quoteRepo, PaymentRepository payments) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
        this.eventRepo = eventRepo;
        this.supplierRepo = supplierRepo;
        this.quoteRepo = quoteRepo;
        this.payments = payments;
    }

    public EventExpenseResponse create(Long schoolId, Long eventId, CreateEventExpenseRequest request) {
        School school = access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.SECRETARY);
        access.validate(request);
        SchoolEvent event = access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        Supplier supplier = request.supplierId() == null ? null : access.require(supplierRepo.findByIdAndSchool_Id(request.supplierId(),schoolId));
        PriceQuote quote = request.quoteId() == null ? null : access.require(quoteRepo.findByIdAndSchool_Id(request.quoteId(),schoolId));
        
        checkQuote(schoolId,eventId,supplier,quote); access.check(quote == null || !repo.existsBySchool_IdAndQuote_Id(schoolId,quote.getId()), "הצעה כבר מקושרת");
        var entity = mapper.toEntity(request, school, event, supplier, quote);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public EventExpenseResponse update(Long schoolId, Long id, UpdateEventExpenseRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL, Role.SECRETARY);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));
        Supplier supplier = request.supplierId() == null ? null : access.require(supplierRepo.findByIdAndSchool_Id(request.supplierId(),schoolId));
        PriceQuote quote = request.quoteId() == null ? null : access.require(quoteRepo.findByIdAndSchool_Id(request.quoteId(),schoolId));
        access.check(!entity.isApproved() && !entity.isCancelled(), "לא ניתן לערוך הוצאה מאושרת או מבוטלת"); checkQuote(schoolId,entity.getEvent().getId(),supplier,quote); access.check(quote == null || (entity.getQuote()!=null && Objects.equals(entity.getQuote().getId(),quote.getId())) || !repo.existsBySchool_IdAndQuote_Id(schoolId,quote.getId()), "הצעה כבר מקושרת");
        mapper.updateEntity(request, entity, supplier, quote);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public EventExpenseResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<EventExpenseResponse> list(Long schoolId, Long eventId) {
        access.read(schoolId);
        access.require(eventRepo.findByIdAndSchool_Id(eventId,schoolId));
        return repo.findBySchool_IdAndEvent_IdOrderByExpenseDateDesc(schoolId,eventId).stream().map(mapper::toResponse).toList();
    }

    private void checkQuote(Long schoolId, Long eventId, Supplier supplier, PriceQuote quote) {
        if (quote != null) access.check(Objects.equals(quote.getEvent().getId(),eventId) && quote.getStatus()==QuoteStatus.APPROVED && supplier!=null && Objects.equals(quote.getSupplier().getId(),supplier.getId()), "הצעת מחיר אינה מתאימה");
    }
    public EventExpenseResponse approve(Long schoolId, Long id) {
        access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL);
        var e=access.require(repo.findByIdAndSchool_Id(id,schoolId));
        access.check(!e.isCancelled(), "הוצאה מבוטלת");
        if (!e.isApproved()) {
            var event=access.require(eventRepo.findByIdAndSchool_Id(e.getEvent().getId(),schoolId));
            access.check(repo.sumApprovedEventExpenses(schoolId,event.getId()).add(e.getTotalAmount()).compareTo(event.getApprovedBudget())<=0,"חריגה מהתקציב");
            e.setApproved(true);
        }
        return mapper.toResponse(repo.saveAndFlush(e));
    }
    public EventExpenseResponse cancel(Long schoolId, Long id) {
        access.write(schoolId, Role.SCHOOL_ADMIN, Role.PRINCIPAL);
        var e=access.require(repo.findByIdAndSchool_Id(id,schoolId));
        access.check(payments.sumPaidByExpense(schoolId,id).signum()==0,"יש לבטל תשלומים תחילה");
        e.setCancelled(true); return mapper.toResponse(repo.saveAndFlush(e));
    }

}
