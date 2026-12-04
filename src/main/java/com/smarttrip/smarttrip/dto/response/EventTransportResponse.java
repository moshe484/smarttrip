package com.smarttrip.smarttrip.dto.response;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record EventTransportResponse(
    Long eventId,
    long totalParticipants,
    long busCount,
    long totalCapacity,
    long confirmedCapacity,
    long assignedPassengers,
    long availableSeats
) {

}
