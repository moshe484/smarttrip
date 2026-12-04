package com.smarttrip.smarttrip.dto.response;

import com.smarttrip.smarttrip.enums.TaskStatus;
import com.smarttrip.smarttrip.enums.TaskPriority;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record EventTaskResponse(
    Long id,
    Long schoolId,
    Long eventId,
    String title,
    String description,
    Long assignedToId,
    TaskStatus status,
    TaskPriority priority,
    LocalDateTime dueAt,
    LocalDateTime reminderAt,
    LocalDateTime completedAt,
    String notes,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
