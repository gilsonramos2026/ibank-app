package com.ibank.dto.withdrawal.response;

import com.ibank.domain.enums.WithdrawalMethod;
import com.ibank.domain.enums.WithdrawalStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record WithdrawalResponse(
        Long id,
        Long accountId,
        Long branchId,
        BigDecimal amount,
        String currency,
        WithdrawalMethod method,
        String code,
        WithdrawalStatus status,
        Instant expiresAt,
        Instant createdAt
) {
}