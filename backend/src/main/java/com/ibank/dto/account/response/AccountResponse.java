package com.ibank.dto.account.response;

import com.ibank.domain.enums.AccountType;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id,
        String accountNumber,
        AccountType type,
        String currency,
        BigDecimal balance,
        boolean active,
        Instant createdAt
) {
}
