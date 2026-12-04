package com.smarttrip.smarttrip.dto.response;

import com.smarttrip.smarttrip.enums.DocumentType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record EventDocumentResponse(
    Long id,
    Long schoolId,
    Long eventId,
    Long quoteId,
    Long expenseId,
    Long paymentId,
    DocumentType documentType,
    String title,
    String originalFileName,
    String contentType,
    Long fileSize,
    Long uploadedById,
    String notes,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
