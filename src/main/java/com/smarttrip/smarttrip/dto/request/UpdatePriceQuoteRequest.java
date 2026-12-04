package com.smarttrip.smarttrip.dto.request;

import com.smarttrip.smarttrip.enums.QuoteStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record UpdatePriceQuoteRequest(
    @NotNull(message = "שדה חובה") @Positive(message = "מזהה לא תקין") Long supplierId,
    @Size(max = 100, message = "הטקסט ארוך מדי") String quoteNumber,
    @NotBlank(message = "שדה חובה") @Size(max = 200, message = "הטקסט ארוך מדי") String title,
    @NotNull(message = "שדה חובה") LocalDate quoteDate,
    LocalDate validUntil,
    @NotNull(message = "שדה חובה") @PositiveOrZero(message = "סכום לא תקין") @Digits(integer = 12, fraction = 2, message = "סכום לא תקין") BigDecimal amountBeforeVat,
    @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal vatRate,
    @NotNull(message = "שדה חובה") QuoteStatus status,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String description,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String notes
) {
    @AssertTrue(message = "תוקף ההצעה אינו תקין")
    public boolean isDateRangeValid() {
        return quoteDate == null || validUntil == null || !validUntil.isBefore(quoteDate);
    }
}
