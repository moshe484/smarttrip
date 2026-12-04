package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.PriceQuoteResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class PriceQuoteMapper {

    public PriceQuote toEntity(CreatePriceQuoteRequest request, School school, SchoolEvent event, Supplier supplier) {
        PriceQuote entity = new PriceQuote();
        entity.setSchool(school);
        entity.setEvent(event);
        requireMatchingId(request.supplierId(), supplier);
        entity.setSupplier(supplier);
        entity.setQuoteNumber(request.quoteNumber());
        entity.setTitle(request.title());
        entity.setQuoteDate(request.quoteDate());
        entity.setValidUntil(request.validUntil());
        entity.setAmountBeforeVat(request.amountBeforeVat());
        entity.setVatRate(request.vatRate());
        entity.setStatus(request.status());
        entity.setDescription(request.description());
        entity.setNotes(request.notes());
        return entity;
    }

    public void updateEntity(UpdatePriceQuoteRequest request, PriceQuote entity, Supplier supplier) {
        requireMatchingId(request.supplierId(), supplier);
        entity.setSupplier(supplier);
        entity.setQuoteNumber(request.quoteNumber());
        entity.setTitle(request.title());
        entity.setQuoteDate(request.quoteDate());
        entity.setValidUntil(request.validUntil());
        entity.setAmountBeforeVat(request.amountBeforeVat());
        entity.setVatRate(request.vatRate());
        entity.setStatus(request.status());
        entity.setDescription(request.description());
        entity.setNotes(request.notes());
    }

    public PriceQuoteResponse toResponse(PriceQuote entity) {
        if (entity == null) return null;
        return new PriceQuoteResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            idOf(entity.getEvent()),
            idOf(entity.getSupplier()),
            entity.getQuoteNumber(),
            entity.getTitle(),
            entity.getQuoteDate(),
            entity.getValidUntil(),
            entity.getAmountBeforeVat(),
            entity.getVatRate(),
            entity.getVatAmount(),
            entity.getTotalAmount(),
            entity.getStatus(),
            entity.getDescription(),
            entity.getNotes(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
