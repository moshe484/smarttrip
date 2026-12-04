package com.smarttrip.smarttrip.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record CreateGradeLevelRequest(
    @NotNull(message = "שדה חובה") @Min(value = 1, message = "ערך קטן מהמותר") Integer gradeNumber,
    @NotBlank(message = "שדה חובה") @Size(max = 50, message = "הטקסט ארוך מדי") String name,
    @NotNull(message = "שדה חובה") Boolean active
) {

}
