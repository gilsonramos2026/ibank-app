package com.ibank.dto.biometric.response;

import java.util.List;

public record RegistrationOptionsResponse(
        String challenge,
        String rpId,
        String rpName,
        String userHandle,
        String userName,
        String userDisplayName,
        List<String> excludeCredentialIds,
        int timeoutMs
) {}
