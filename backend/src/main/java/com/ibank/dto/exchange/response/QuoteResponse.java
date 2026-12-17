package com.ibank.dto.exchange.response;

import java.math.BigDecimal;

public record QuoteResponse(
        String from,
        String to,
        BigDecimal amount,
        BigDecimal rate,
        BigDecimal fee,
        BigDecimal converted
) {}