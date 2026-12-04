package com.smarttrip.smarttrip.dto.common;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(Instant timestamp, int status,
                               String message, List<FieldError> errors) {
    public record FieldError(String field, String message) {}
}
