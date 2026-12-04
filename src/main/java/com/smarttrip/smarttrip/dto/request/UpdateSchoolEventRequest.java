package com.smarttrip.smarttrip.dto.request;

import com.smarttrip.smarttrip.enums.EventType;
import com.smarttrip.smarttrip.enums.EventStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record UpdateSchoolEventRequest(
    @NotBlank(message = "שדה חובה") @Size(max = 200, message = "הטקסט ארוך מדי") String title,
    @NotNull(message = "שדה חובה") EventType eventType,
    @NotNull(message = "שדה חובה") EventStatus status,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String description,
    @Size(max = 250, message = "הטקסט ארוך מדי") String destination,
    @NotNull(message = "שדה חובה") LocalDateTime startAt,
    @NotNull(message = "שדה חובה") LocalDateTime endAt,
    @Size(max = 250, message = "הטקסט ארוך מדי") String departureLocation,
    @Size(max = 250, message = "הטקסט ארוך מדי") String returnLocation,
    @Positive(message = "מזהה לא תקין") Long coordinatorId,
    @NotNull(message = "שדה חובה") @PositiveOrZero(message = "סכום לא תקין") @Digits(integer = 12, fraction = 2, message = "סכום לא תקין") BigDecimal approvedBudget,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String itinerary,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String notes
) {
    @AssertTrue(message = "מועד הסיום חייב להיות אחרי ההתחלה")
    public boolean isDateRangeValid() {
        return startAt == null || endAt == null || endAt.isAfter(startAt);
    }
}
