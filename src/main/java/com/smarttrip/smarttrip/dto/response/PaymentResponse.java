package com.smarttrip.smarttrip.dto.response;

import com.smarttrip.smarttrip.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record PaymentResponse(
    Long id,
    Long schoolId,
    Long expenseId,
    BigDecimal amount,
    LocalDate paymentDate,
    PaymentMethod paymentMethod,
    String referenceNumber,
    String receiptNumber,
    Long recordedById,
    boolean cancelled,
    String notes,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
