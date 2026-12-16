package com.ibank.dto.deposit.response;

import com.ibank.domain.enums.DepositMethod;
import java.math.BigDecimal;
import java.time.Instant;

public record DepositResponse(
        Long id,
        String reference,
        Long accountId,
        String accountNumber,
        BigDecimal amount,
        String currency,
        DepositMethod method,
        BigDecimal balanceAfter,
        String note,
        Instant createdAt
) {}
