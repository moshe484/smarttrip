package com.smarttrip.smarttrip.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record CreateEventParticipantRequest(
    @NotNull(message = "שדה חובה") @Positive(message = "מזהה לא תקין") Long classRoomId,
    @NotNull(message = "שדה חובה") @Min(value = 0, message = "ערך קטן מהמותר") Integer plannedStudents,
    @NotNull(message = "שדה חובה") @Min(value = 0, message = "ערך קטן מהמותר") Integer confirmedStudents,
    @NotNull(message = "שדה חובה") @Min(value = 0, message = "ערך קטן מהמותר") Integer teacherCount,
    @NotNull(message = "שדה חובה") @Min(value = 0, message = "ערך קטן מהמותר") Integer parentEscortCount,
    @Size(max = 1000, message = "הטקסט ארוך מדי") String notes
) {

}
