package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.PaymentResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class PaymentMapper {

    public Payment toEntity(CreatePaymentRequest request, School school, EventExpense expense, AppUser recordedBy) {
        Payment entity = new Payment();
        entity.setSchool(school);
        entity.setExpense(expense);
        entity.setRecordedBy(recordedBy);
        entity.setAmount(request.amount());
        entity.setPaymentDate(request.paymentDate());
        entity.setPaymentMethod(request.paymentMethod());
        entity.setReferenceNumber(request.referenceNumber());
        entity.setReceiptNumber(request.receiptNumber());
        entity.setNotes(request.notes());
        return entity;
    }

    public void updateEntity(UpdatePaymentRequest request, Payment entity) {
        entity.setAmount(request.amount());
        entity.setPaymentDate(request.paymentDate());
        entity.setPaymentMethod(request.paymentMethod());
        entity.setReferenceNumber(request.referenceNumber());
        entity.setReceiptNumber(request.receiptNumber());
        entity.setNotes(request.notes());
    }

    public PaymentResponse toResponse(Payment entity) {
        if (entity == null) return null;
        return new PaymentResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            idOf(entity.getExpense()),
            entity.getAmount(),
            entity.getPaymentDate(),
            entity.getPaymentMethod(),
            entity.getReferenceNumber(),
            entity.getReceiptNumber(),
            idOf(entity.getRecordedBy()),
            entity.isCancelled(),
            entity.getNotes(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
