package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.EventDocumentResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class EventDocumentMapper {

    public EventDocument toEntity(CreateEventDocumentRequest request, School school, SchoolEvent event, AppUser uploadedBy, PriceQuote quote, EventExpense expense, Payment payment, String originalFileName, String storageKey, String contentType, Long fileSize) {
        EventDocument entity = new EventDocument();
        entity.setSchool(school);
        entity.setEvent(event);
        entity.setUploadedBy(uploadedBy);
        requireMatchingId(request.quoteId(), quote);
        entity.setQuote(quote);
        requireMatchingId(request.expenseId(), expense);
        entity.setExpense(expense);
        requireMatchingId(request.paymentId(), payment);
        entity.setPayment(payment);
        entity.setDocumentType(request.documentType());
        entity.setTitle(request.title());
        entity.setNotes(request.notes());
        entity.setOriginalFileName(originalFileName);
        entity.setStorageKey(storageKey);
        entity.setContentType(contentType);
        entity.setFileSize(fileSize);
        return entity;
    }

    public void updateEntity(UpdateEventDocumentRequest request, EventDocument entity) {
        entity.setDocumentType(request.documentType());
        entity.setTitle(request.title());
        entity.setNotes(request.notes());
    }

    public EventDocumentResponse toResponse(EventDocument entity) {
        if (entity == null) return null;
        return new EventDocumentResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            idOf(entity.getEvent()),
            idOf(entity.getQuote()),
            idOf(entity.getExpense()),
            idOf(entity.getPayment()),
            entity.getDocumentType(),
            entity.getTitle(),
            entity.getOriginalFileName(),
            entity.getContentType(),
            entity.getFileSize(),
            idOf(entity.getUploadedBy()),
            entity.getNotes(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
