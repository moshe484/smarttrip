package com.smarttrip.smarttrip.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record UpdateEventBusRequest(
    @Positive(message = "מזהה לא תקין") Long supplierId,
    @NotNull(message = "שדה חובה") @Min(value = 1, message = "ערך קטן מהמותר") Integer busNumber,
    @Size(max = 30, message = "הטקסט ארוך מדי") String vehicleNumber,
    @NotNull(message = "שדה חובה") @Min(value = 1, message = "ערך קטן מהמותר") Integer capacity,
    @NotNull(message = "שדה חובה") @Min(value = 0, message = "ערך קטן מהמותר") Integer assignedPassengers,
    @Size(max = 150, message = "הטקסט ארוך מדי") String driverName,
    @Size(max = 30, message = "הטקסט ארוך מדי") String driverPhone,
    @Size(max = 150, message = "הטקסט ארוך מדי") String responsibleTeacher,
    LocalDateTime departureAt,
    LocalDateTime returnAt,
    @Size(max = 250, message = "הטקסט ארוך מדי") String pickupLocation,
    @NotNull(message = "שדה חובה") Boolean confirmed,
    @Size(max = 1000, message = "הטקסט ארוך מדי") String notes
) {
    @AssertTrue(message = "מספר הנוסעים חורג מהקיבולת")
    public boolean isCapacityValid() {
        return capacity == null || assignedPassengers == null || assignedPassengers <= capacity;
    }

    @AssertTrue(message = "מועד החזרה חייב להיות אחרי היציאה")
    public boolean isDateRangeValid() {
        return departureAt == null || returnAt == null || returnAt.isAfter(departureAt);
    }
}
