package com.smarttrip.smarttrip.dto.response;

import com.smarttrip.smarttrip.enums.SupplierType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record SupplierResponse(
    Long id,
    Long schoolId,
    String companyName,
    SupplierType supplierType,
    String businessNumber,
    String contactName,
    String phone,
    String email,
    String address,
    String website,
    boolean active,
    String notes,
    Instant createdAt,
    Instant updatedAt,
    Long version
) {

}
