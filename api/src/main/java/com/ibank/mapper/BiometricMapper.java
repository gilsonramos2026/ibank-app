package com.ibank.mapper;

import com.ibank.domain.entity.BiometricCredential;
import com.ibank.dto.biometric.request.RegisterBiometricRequest;
import com.ibank.dto.biometric.response.AssertionOptionsResponse;
import com.ibank.dto.biometric.response.BiometricCredentialResponse;
import com.ibank.dto.biometric.response.RegistrationOptionsResponse;
import java.util.List;

public final class BiometricMapper {

    private BiometricMapper() {}

    public static BiometricCredential toEntity(
            Long userId,
            RegisterBiometricRequest request,
            String credentialId,
            String publicKey,
            int algorithm,
            long signCount
    ) {
        String normalizedDevice = (request.deviceName() == null || request.deviceName().isBlank())
                ? "Authenticator"
                : request.deviceName().trim();

        return BiometricCredential.builder()
                .userId(userId)
                .credentialId(credentialId)
                .publicKey(publicKey)
                .algorithm(algorithm)
                .signCount(signCount)
                .deviceName(normalizedDevice)
                .build();
    }

    public static BiometricCredentialResponse toResponse(BiometricCredential entity) {
        if (entity == null) {
            return null;
        }
        return new BiometricCredentialResponse(
                entity.getId(),
                entity.getDeviceName(),
                entity.getCreatedAt(),
                entity.getLastUsedAt()
        );
    }

    public static List<BiometricCredentialResponse> toResponseList(List<BiometricCredential> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(BiometricMapper::toResponse)
                .toList();
    }

    public static RegistrationOptionsResponse toRegistrationOptionsResponse(
            String challenge,
            String rpId,
            String rpName,
            String userHandle,
            String userName,
            String userDisplayName,
            List<String> excludeCredentialIds,
            int timeoutMs
    ) {
        return new RegistrationOptionsResponse(
                challenge,
                rpId,
                rpName,
                userHandle,
                userName,
                userDisplayName,
                excludeCredentialIds == null ? List.of() : excludeCredentialIds,
                timeoutMs
        );
    }

    public static AssertionOptionsResponse toAssertionOptionsResponse(
            String challenge,
            String rpId,
            List<String> allowCredentialIds,
            int timeoutMs
    ) {
        return new AssertionOptionsResponse(
                challenge,
                rpId,
                allowCredentialIds == null ? List.of() : allowCredentialIds,
                timeoutMs
        );
    }
}
