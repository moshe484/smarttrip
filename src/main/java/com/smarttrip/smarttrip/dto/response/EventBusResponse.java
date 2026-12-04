package com.smarttrip.smarttrip.dto.response;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record EventBusResponse(
    Long id,
    Long schoolId,
    Long eventId,
    Long supplierId,
    Integer busNumber,
    String vehicleNumber,
    Integer capacity,
    Integer assignedPassengers,
    int availableSeats,
    String driverName,
    String driverPhone,
    String responsibleTeacher,
    LocalDateTime departureAt,
    LocalDateTime returnAt,
    String pickupLocation,
    boolean confirmed,
    String notes,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
