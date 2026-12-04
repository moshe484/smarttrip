package com.smarttrip.smarttrip.dto.response;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ClassRoomResponse(
    Long id,
    Long schoolId,
    Long gradeLevelId,
    Integer classNumber,
    String name,
    String teacherName,
    Integer studentCount,
    boolean active,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
