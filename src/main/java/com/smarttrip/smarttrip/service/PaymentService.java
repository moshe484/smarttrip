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
public class PaymentService {
    private final SchoolAccessService access;
    private final PaymentRepository repo;
    private final EventExpenseRepository expenses;
    private final PaymentMapper mapper;

    public PaymentService(SchoolAccessService access, PaymentRepository repo, EventExpenseRepository expenses, PaymentMapper mapper) {
        this.access = access;
        this.repo = repo;
        this.expenses = expenses;
        this.mapper = mapper;
    }

    private void check(EventExpense e, BigDecimal amount, BigDecimal alreadyPaid) {
        access.check(e.isApproved() && !e.isCancelled(),"הוצאה אינה מאושרת או מבוטלת");
        access.check(alreadyPaid.add(amount).compareTo(e.getTotalAmount())<=0,"תשלום חורג מהיתרה");
    }
    public PaymentResponse create(Long schoolId, Long expenseId, CreatePaymentRequest request) {
        var school=access.write(schoolId,Role.SCHOOL_ADMIN,Role.PRINCIPAL,Role.SECRETARY); access.validate(request);
        var e=access.require(expenses.findByIdAndSchool_Id(expenseId,schoolId));
        check(e,request.amount(),repo.sumPaidByExpense(schoolId,expenseId));
        var actor=access.actor();
        return mapper.toResponse(repo.saveAndFlush(mapper.toEntity(request,school,e,actor.getRole()==Role.SUPER_ADMIN?null:actor)));
    }
    public PaymentResponse update(Long schoolId, Long id, UpdatePaymentRequest request) {
        access.write(schoolId,Role.SCHOOL_ADMIN,Role.PRINCIPAL,Role.SECRETARY); access.validate(request);
        var p=access.require(repo.findByIdAndSchool_Id(id,schoolId));
        access.check(!p.isCancelled(),"תשלום מבוטל");
        var e=access.require(expenses.findByIdAndSchool_Id(p.getExpense().getId(),schoolId));
        check(e,request.amount(),repo.sumPaidByExpense(schoolId,e.getId()).subtract(p.getAmount()));
        mapper.updateEntity(request,p); return mapper.toResponse(repo.saveAndFlush(p));
    }
    public PaymentResponse cancel(Long schoolId, Long id) {
        access.write(schoolId,Role.SCHOOL_ADMIN,Role.PRINCIPAL); var p=access.require(repo.findByIdAndSchool_Id(id,schoolId));
        p.setCancelled(true); return mapper.toResponse(repo.saveAndFlush(p));
    }
    public PaymentResponse get(Long schoolId, Long id) { access.read(schoolId); return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId))); }
    public List<PaymentResponse> list(Long schoolId, Long expenseId) { access.read(schoolId); access.require(expenses.findByIdAndSchool_Id(expenseId,schoolId)); return repo.findBySchool_IdAndExpense_IdOrderByPaymentDateDesc(schoolId,expenseId).stream().map(mapper::toResponse).toList(); }

}
