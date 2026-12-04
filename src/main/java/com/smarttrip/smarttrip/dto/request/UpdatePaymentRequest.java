package com.smarttrip.smarttrip.dto.request;

import com.smarttrip.smarttrip.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record UpdatePaymentRequest(
    @NotNull(message = "שדה חובה") @Positive(message = "סכום לא תקין") @Digits(integer = 12, fraction = 2, message = "סכום לא תקין") BigDecimal amount,
    @NotNull(message = "שדה חובה") LocalDate paymentDate,
    @NotNull(message = "שדה חובה") PaymentMethod paymentMethod,
    @Size(max = 100, message = "הטקסט ארוך מדי") String referenceNumber,
    @Size(max = 100, message = "הטקסט ארוך מדי") String receiptNumber,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String notes
) {

}
