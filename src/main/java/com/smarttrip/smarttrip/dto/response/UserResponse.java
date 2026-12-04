package com.smarttrip.smarttrip.dto.response;

import com.smarttrip.smarttrip.enums.Role;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record UserResponse(
    Long id,
    Long schoolId,
    String username,
    String fullName,
    String email,
    String phone,
    Role role,
    boolean enabled,
    boolean mustChangePassword,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
