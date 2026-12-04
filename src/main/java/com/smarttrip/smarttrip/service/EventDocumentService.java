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
public class EventDocumentService {
    private final SchoolAccessService access;
    private final EventDocumentRepository repo;
    private final SchoolEventRepository events;
    private final PriceQuoteRepository quotes;
    private final EventExpenseRepository expenses;
    private final PaymentRepository payments;
    private final EventDocumentMapper mapper;

    public EventDocumentService(SchoolAccessService access, EventDocumentRepository repo, SchoolEventRepository events, PriceQuoteRepository quotes, EventExpenseRepository expenses, PaymentRepository payments, EventDocumentMapper mapper) {
        this.access = access;
        this.repo = repo;
        this.events = events;
        this.quotes = quotes;
        this.expenses = expenses;
        this.payments = payments;
        this.mapper = mapper;
    }

    // Internal metadata registration only: storage parameters must originate from trusted storage service.
    public EventDocumentResponse registerStoredDocument(Long schoolId, Long eventId, CreateEventDocumentRequest request, String originalFileName, String storageKey, String contentType, Long fileSize) {
        var school=access.write(schoolId,Role.SCHOOL_ADMIN,Role.PRINCIPAL,Role.SECRETARY,Role.TRIP_COORDINATOR,Role.SOCIAL_COORDINATOR); access.validate(request);
        var event=access.require(events.findByIdAndSchool_Id(eventId,schoolId));
        var q=request.quoteId()==null?null:access.require(quotes.findByIdAndSchool_Id(request.quoteId(),schoolId));
        var e=request.expenseId()==null?null:access.require(expenses.findByIdAndSchool_Id(request.expenseId(),schoolId));
        var p=request.paymentId()==null?null:access.require(payments.findByIdAndSchool_Id(request.paymentId(),schoolId));
        access.check(q==null || Objects.equals(q.getEvent().getId(),eventId),"הצעה אינה שייכת לאירוע");
        access.check(e==null || Objects.equals(e.getEvent().getId(),eventId),"הוצאה אינה שייכת לאירוע");
        access.check(p==null || (Objects.equals(p.getExpense().getSchool().getId(),schoolId) && Objects.equals(p.getExpense().getEvent().getId(),eventId) && (e==null || Objects.equals(e.getId(),p.getExpense().getId()))),"תשלום אינו מתאים");
        access.check(q==null || e==null || (e.getQuote()!=null && Objects.equals(e.getQuote().getId(),q.getId())),"הצעה והוצאה אינן תואמות");
        access.check(originalFileName!=null && !originalFileName.isBlank() && originalFileName.length()<=255 && storageKey!=null && storageKey.startsWith(schoolId+"/") && storageKey.length()<=500 && contentType!=null && !contentType.isBlank() && contentType.length()<=150 && fileSize!=null && fileSize>0 && fileSize<=20L*1024*1024,"פרטי קובץ לא תקינים");
        access.check(!repo.existsByStorageKey(storageKey),"קובץ כבר רשום");
        var actor=access.actor(); return mapper.toResponse(repo.saveAndFlush(mapper.toEntity(request,school,event,actor.getRole()==Role.SUPER_ADMIN?null:actor,q,e,p,originalFileName,storageKey,contentType,fileSize)));
    }
    public EventDocumentResponse update(Long schoolId, Long id, UpdateEventDocumentRequest request) {
        access.write(schoolId,Role.SCHOOL_ADMIN,Role.PRINCIPAL,Role.SECRETARY,Role.TRIP_COORDINATOR,Role.SOCIAL_COORDINATOR); access.validate(request);
        var e=access.require(repo.findByIdAndSchool_Id(id,schoolId)); mapper.updateEntity(request,e); return mapper.toResponse(repo.saveAndFlush(e));
    }
    public EventDocumentResponse get(Long schoolId, Long id) { access.read(schoolId); return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId))); }
    public List<EventDocumentResponse> list(Long schoolId, Long eventId) { access.read(schoolId); access.require(events.findByIdAndSchool_Id(eventId,schoolId)); return repo.findBySchool_IdAndEvent_IdOrderByCreatedAtDesc(schoolId,eventId).stream().map(mapper::toResponse).toList(); }

}
