package com.ibank.dto.savings.response;

import java.math.BigDecimal;

public record CloseSavingsResponse(
        SavingsResponse savings,
        BigDecimal interest,
        BigDecimal payout,
        boolean early
) {
}
