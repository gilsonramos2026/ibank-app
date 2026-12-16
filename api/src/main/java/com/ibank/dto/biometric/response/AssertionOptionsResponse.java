package com.ibank.dto.biometric.response;

import java.util.List;

public record AssertionOptionsResponse(
        String challenge,
        String rpId,
        List<String> allowCredentialIds,
        int timeoutMs
) {}