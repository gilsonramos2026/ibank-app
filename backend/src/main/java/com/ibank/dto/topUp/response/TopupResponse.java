package com.ibank.dto.topUp.response;

import java.math.BigDecimal;
import java.time.Instant;

public record TopupResponse(
        String reference,
        String phoneNumber,
        String carrier,
        BigDecimal amount,
        String currency,
        Instant createdAt
) {}