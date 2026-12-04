package com.smarttrip.smarttrip.dto.request;

import com.smarttrip.smarttrip.enums.SupplierType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record CreateSupplierRequest(
    @NotBlank(message = "שדה חובה") @Size(max = 200, message = "הטקסט ארוך מדי") String companyName,
    @NotNull(message = "שדה חובה") SupplierType supplierType,
    @Size(max = 30, message = "הטקסט ארוך מדי") String businessNumber,
    @Size(max = 150, message = "הטקסט ארוך מדי") String contactName,
    @Size(max = 30, message = "הטקסט ארוך מדי") String phone,
    @Email(message = "כתובת דוא״ל לא תקינה") @Size(max = 150) String email,
    @Size(max = 250, message = "הטקסט ארוך מדי") String address,
    @Size(max = 300, message = "הטקסט ארוך מדי") String website,
    @NotNull(message = "שדה חובה") Boolean active,
    @Size(max = 20000, message = "הטקסט ארוך מדי") String notes
) {

}
