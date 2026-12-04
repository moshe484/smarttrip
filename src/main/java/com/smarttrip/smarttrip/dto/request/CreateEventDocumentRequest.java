package com.smarttrip.smarttrip.dto.request;

import com.smarttrip.smarttrip.enums.DocumentType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record CreateEventDocumentRequest(
    @Positive(message = "מזהה לא תקין") Long quoteId,
    @Positive(message = "מזהה לא תקין") Long expenseId,
    @Positive(message = "מזהה לא תקין") Long paymentId,
    @NotNull(message = "שדה חובה") DocumentType documentType,
    @NotBlank(message = "שדה חובה") @Size(max = 200, message = "הטקסט ארוך מדי") String title,
    @Size(max = 1000, message = "הטקסט ארוך מדי") String notes
) {

}
