package com.smarttrip.smarttrip.dto.response;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record EventParticipantResponse(
    Long id,
    Long schoolId,
    Long eventId,
    Long classRoomId,
    Integer plannedStudents,
    Integer confirmedStudents,
    Integer teacherCount,
    Integer parentEscortCount,
    int totalParticipants,
    String notes,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
