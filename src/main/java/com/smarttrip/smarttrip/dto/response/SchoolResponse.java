package com.smarttrip.smarttrip.dto.response;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record SchoolResponse(
    Long id,
    String name,
    String schoolCode,
    String city,
    String address,
    String phone,
    String email,
    String principalName,
    boolean active,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
