package com.smarttrip.smarttrip.dto.response;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record EventExpenseResponse(
    Long id,
    Long schoolId,
    Long eventId,
    Long supplierId,
    Long quoteId,
    String title,
    BigDecimal totalAmount,
    LocalDate expenseDate,
    LocalDate dueDate,
    String invoiceNumber,
    boolean approved,
    boolean cancelled,
    String notes,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
