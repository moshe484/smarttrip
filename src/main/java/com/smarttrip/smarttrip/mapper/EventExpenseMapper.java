package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.EventExpenseResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class EventExpenseMapper {

    public EventExpense toEntity(CreateEventExpenseRequest request, School school, SchoolEvent event, Supplier supplier, PriceQuote quote) {
        EventExpense entity = new EventExpense();
        entity.setSchool(school);
        entity.setEvent(event);
        requireMatchingId(request.supplierId(), supplier);
        entity.setSupplier(supplier);
        requireMatchingId(request.quoteId(), quote);
        entity.setQuote(quote);
        entity.setTitle(request.title());
        entity.setTotalAmount(request.totalAmount());
        entity.setExpenseDate(request.expenseDate());
        entity.setDueDate(request.dueDate());
        entity.setInvoiceNumber(request.invoiceNumber());
        entity.setNotes(request.notes());
        return entity;
    }

    public void updateEntity(UpdateEventExpenseRequest request, EventExpense entity, Supplier supplier, PriceQuote quote) {
        requireMatchingId(request.supplierId(), supplier);
        entity.setSupplier(supplier);
        requireMatchingId(request.quoteId(), quote);
        entity.setQuote(quote);
        entity.setTitle(request.title());
        entity.setTotalAmount(request.totalAmount());
        entity.setExpenseDate(request.expenseDate());
        entity.setDueDate(request.dueDate());
        entity.setInvoiceNumber(request.invoiceNumber());
        entity.setNotes(request.notes());
    }

    public EventExpenseResponse toResponse(EventExpense entity) {
        if (entity == null) return null;
        return new EventExpenseResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            idOf(entity.getEvent()),
            idOf(entity.getSupplier()),
            idOf(entity.getQuote()),
            entity.getTitle(),
            entity.getTotalAmount(),
            entity.getExpenseDate(),
            entity.getDueDate(),
            entity.getInvoiceNumber(),
            entity.isApproved(),
            entity.isCancelled(),
            entity.getNotes(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
