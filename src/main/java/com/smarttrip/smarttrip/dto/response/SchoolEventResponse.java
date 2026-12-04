package com.smarttrip.smarttrip.dto.response;

import com.smarttrip.smarttrip.enums.EventType;
import com.smarttrip.smarttrip.enums.EventStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record SchoolEventResponse(
    Long id,
    Long schoolId,
    String title,
    EventType eventType,
    EventStatus status,
    String description,
    String destination,
    LocalDateTime startAt,
    LocalDateTime endAt,
    String departureLocation,
    String returnLocation,
    Long coordinatorId,
    Long createdById,
    BigDecimal approvedBudget,
    String itinerary,
    String notes,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
