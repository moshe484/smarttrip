package com.smarttrip.smarttrip.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record UpdateEventExpenseRequest(
    @Positive(message = "מזהה לא תקין") Long supplierId,
    @Positive(message = "מזהה לא תקין") Long quoteId,
    @NotBlank(message = "שדה חובה") @Size(max = 200, message = "הטקסט ארוך מדי") String title,
    @NotNull(message = "שדה חובה") @PositiveOrZero(message = "סכום לא תקין") @Digits(integer = 12, fraction = 2, message = "סכום לא תקין") BigDecimal totalAmount,
    @NotNull(message = "שדה חובה") LocalDate expenseDate,
    LocalDate dueDate,
    @Size(max = 100, message = "הטקסט ארוך מדי") String invoiceNumber,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String notes
) {

}
