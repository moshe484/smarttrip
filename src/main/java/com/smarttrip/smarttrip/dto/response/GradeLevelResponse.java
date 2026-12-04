package com.smarttrip.smarttrip.dto.response;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record GradeLevelResponse(
    Long id,
    Long schoolId,
    Integer gradeNumber,
    String name,
    boolean active,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
