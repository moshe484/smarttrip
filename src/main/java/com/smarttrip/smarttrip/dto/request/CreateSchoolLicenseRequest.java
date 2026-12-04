package com.smarttrip.smarttrip.dto.request;

import com.smarttrip.smarttrip.enums.LicenseType;
import com.smarttrip.smarttrip.enums.LicenseStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record CreateSchoolLicenseRequest(
    @NotNull(message = "שדה חובה") LicenseType licenseType,
    @NotNull(message = "שדה חובה") LicenseStatus status,
    @NotNull(message = "שדה חובה") Instant startAt,
    @NotNull(message = "שדה חובה") Instant endAt,
    @NotNull(message = "שדה חובה") @Min(value = 1, message = "ערך קטן מהמותר") Integer maxUsers,
    @NotNull(message = "שדה חובה") @PositiveOrZero(message = "סכום לא תקין") @Digits(integer = 12, fraction = 2, message = "סכום לא תקין") BigDecimal monthlyPrice,
    @Size(max = 1000, message = "הטקסט ארוך מדי") String notes
) {
    @AssertTrue(message = "תאריך הסיום חייב להיות אחרי ההתחלה")
    public boolean isDateRangeValid() {
        return startAt == null || endAt == null || endAt.isAfter(startAt);
    }
}
