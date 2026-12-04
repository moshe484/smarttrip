package com.smarttrip.smarttrip.dto.request;

import com.smarttrip.smarttrip.enums.Role;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record CreateUserRequest(
    @NotBlank(message = "שדה חובה") @Size(max = 100, message = "הטקסט ארוך מדי") String username,
    @NotBlank(message = "שדה חובה") @Size(max = 150, message = "הטקסט ארוך מדי") String fullName,
    @Email(message = "כתובת דוא״ל לא תקינה") @Size(max = 150) String email,
    @Size(max = 30, message = "הטקסט ארוך מדי") String phone,
    @NotNull(message = "שדה חובה") Role role,
    @NotNull(message = "שדה חובה") Boolean enabled,
    @NotBlank(message = "יש להזין סיסמה") @Size(min = 1, max = 128, message = "אורך סיסמה נדרש: 1 עד 128 תווים") String password
) {

}
