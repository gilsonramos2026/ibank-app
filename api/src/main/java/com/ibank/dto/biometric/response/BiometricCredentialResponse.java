package com.ibank.dto.biometric.response;

import java.time.Instant;

public record BiometricCredentialResponse(
        Long id,
        String deviceName,
        Instant createdAt,
        Instant lastUsedAt
) {}
