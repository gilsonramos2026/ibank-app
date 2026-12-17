package com.ibank.dto.savings.response;

import com.ibank.domain.enums.SavingsStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record SavingsResponse(
        Long id,
        String name,
        BigDecimal principal,
        String currency,
        int termMonths,
        BigDecimal annualRate,
        LocalDate openedAt,
        LocalDate maturityDate,
        SavingsStatus status,
        BigDecimal accruedInterest,
        BigDecimal projectedInterest,
        Long sourceAccountId,
        Instant closedAt
) {
}
