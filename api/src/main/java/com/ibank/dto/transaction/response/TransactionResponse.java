package com.ibank.dto.transaction.response;

import com.ibank.domain.enums.Direction;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionStatus;
import com.ibank.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        String reference,
        Long accountId,
        String accountNumber,
        TransactionType type,
        Direction direction,
        TransactionCategory category,
        BigDecimal amount,
        BigDecimal fee,
        String currency,
        BigDecimal balanceAfter,
        String description,
        String counterpartName,
        String counterpartAccount,
        TransactionStatus status,
        Instant createdAt
) {
}
