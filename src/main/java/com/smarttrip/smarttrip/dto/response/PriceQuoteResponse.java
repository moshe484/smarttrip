package com.smarttrip.smarttrip.dto.response;

import com.smarttrip.smarttrip.enums.QuoteStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record PriceQuoteResponse(
    Long id,
    Long schoolId,
    Long eventId,
    Long supplierId,
    String quoteNumber,
    String title,
    LocalDate quoteDate,
    LocalDate validUntil,
    BigDecimal amountBeforeVat,
    BigDecimal vatRate,
    BigDecimal vatAmount,
    BigDecimal totalAmount,
    QuoteStatus status,
    String description,
    String notes,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
