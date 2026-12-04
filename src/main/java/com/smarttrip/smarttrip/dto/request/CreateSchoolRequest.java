package com.smarttrip.smarttrip.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record CreateSchoolRequest(
    @NotBlank(message = "שדה חובה") @Size(max = 150, message = "הטקסט ארוך מדי") String name,
    @NotBlank(message = "שדה חובה") @Size(max = 30, message = "הטקסט ארוך מדי") String schoolCode,
    @Size(max = 100, message = "הטקסט ארוך מדי") String city,
    @Size(max = 250, message = "הטקסט ארוך מדי") String address,
    @Size(max = 30, message = "הטקסט ארוך מדי") String phone,
    @Email(message = "כתובת דוא״ל לא תקינה") @Size(max = 150) String email,
    @Size(max = 150, message = "הטקסט ארוך מדי") String principalName,
    @NotNull(message = "שדה חובה") Boolean active
) {

}
