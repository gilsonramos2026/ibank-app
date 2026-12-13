package com.ibank.dto.beneficiary.response;

import java.time.Instant;

public record BeneficiaryResponse(
        Long id,
        String name,
        String accountNumber,
        String bankName,
        String phone,
        boolean favorite,
        Instant createdAt
) {}
