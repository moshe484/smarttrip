package com.smarttrip.smarttrip.dto.response;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record EventBudgetResponse(
    Long eventId,
    BigDecimal approvedBudget,
    BigDecimal approvedExpenses,
    BigDecimal paidAmount,
    BigDecimal remainingToPay,
    BigDecimal availableBudget
) {

}
