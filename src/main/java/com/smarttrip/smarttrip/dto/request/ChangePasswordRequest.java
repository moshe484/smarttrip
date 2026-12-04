package com.smarttrip.smarttrip.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ChangePasswordRequest(
    @NotBlank @Size(max = 128) String currentPassword,
    @NotBlank @Size(min = 1, max = 128) String newPassword
) {

}
