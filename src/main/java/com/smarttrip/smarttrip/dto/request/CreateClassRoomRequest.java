package com.smarttrip.smarttrip.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record CreateClassRoomRequest(
    @NotNull(message = "שדה חובה") @Positive(message = "מזהה לא תקין") Long gradeLevelId,
    @NotNull(message = "שדה חובה") @Min(value = 1, message = "ערך קטן מהמותר") Integer classNumber,
    @NotBlank(message = "שדה חובה") @Size(max = 50, message = "הטקסט ארוך מדי") String name,
    @Size(max = 150, message = "הטקסט ארוך מדי") String teacherName,
    @NotNull(message = "שדה חובה") @Min(value = 0, message = "ערך קטן מהמותר") Integer studentCount,
    @NotNull(message = "שדה חובה") Boolean active
) {

}
