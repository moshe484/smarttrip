package com.smarttrip.smarttrip.dto.response;

import com.smarttrip.smarttrip.enums.LicenseType;
import com.smarttrip.smarttrip.enums.LicenseStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record SchoolLicenseResponse(
    Long id,
    Long schoolId,
    LicenseType licenseType,
    LicenseStatus status,
    Instant startAt,
    Instant endAt,
    Integer maxUsers,
    BigDecimal monthlyPrice,
    String notes,
    boolean valid,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
