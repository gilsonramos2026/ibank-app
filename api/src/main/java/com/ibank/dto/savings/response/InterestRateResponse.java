package com.ibank.dto.savings.response;

import java.math.BigDecimal;

public record InterestRateResponse(
        Long id,
        int termMonths,
        BigDecimal annualRate,
        BigDecimal minAmount
) {
}
