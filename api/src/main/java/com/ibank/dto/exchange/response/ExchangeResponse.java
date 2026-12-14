package com.ibank.dto.exchange.response;

import java.math.BigDecimal;
import java.time.Instant;

public record ExchangeResponse(
        String reference,
        Long fromAccountId,
        Long toAccountId,
        String fromCurrency,
        String toCurrency,
        BigDecimal sold,
        BigDecimal bought,
        BigDecimal rate,
        BigDecimal fee,
        Instant createdAt
) {}