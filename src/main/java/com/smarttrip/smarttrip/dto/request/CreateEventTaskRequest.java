package com.smarttrip.smarttrip.dto.request;

import com.smarttrip.smarttrip.enums.TaskStatus;
import com.smarttrip.smarttrip.enums.TaskPriority;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record CreateEventTaskRequest(
    @NotBlank(message = "שדה חובה") @Size(max = 200, message = "הטקסט ארוך מדי") String title,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String description,
    @Positive(message = "מזהה לא תקין") Long assignedToId,
    @NotNull(message = "שדה חובה") TaskStatus status,
    @NotNull(message = "שדה חובה") TaskPriority priority,
    LocalDateTime dueAt,
    LocalDateTime reminderAt,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String notes
) {
    @AssertTrue(message = "התזכורת חייבת להיות לפני מועד המשימה או במועד זה")
    public boolean isReminderValid() {
        return dueAt == null || reminderAt == null || !reminderAt.isAfter(dueAt);
    }
}
