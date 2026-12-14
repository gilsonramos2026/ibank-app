package com.ibank.service.impl;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.OtpToken;
import com.ibank.domain.enums.OtpPurpose;
import com.ibank.exception.ApiException;
import com.ibank.repository.OtpTokenRepository;
import com.ibank.service.OtpService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private static final int MAX_ATTEMPTS = 5;

    private final OtpTokenRepository repository;
    private final AppProperties props;
    private final SecureRandom random = new SecureRandom();

    @Override
    @Transactional
    public String generate(String email, OtpPurpose purpose, Long userId, Long referenceId) {
        if (email == null || email.isBlank()) {
            throw ApiException.badRequest("Email is required");
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);

        // Invalida codigos anteriores ainda abertos para o mesmo contexto
        repository.findByEmailAndPurposeAndReferenceIdAndUsedFalse(normalized, purpose, referenceId)
                .forEach(t -> t.setUsed(true));

        String code = String.format("%06d", random.nextInt(1_000_000));
        Instant expiresAt = Instant.now().plus(props.otp().expirationMinutes(), ChronoUnit.MINUTES);

        repository.save(OtpToken.builder()
                .email(normalized)
                .purpose(purpose)
                .code(code)
                .userId(userId)
                .referenceId(referenceId)
                .expiresAt(expiresAt)
                .build());

        return code;
    }

    /** noRollbackFor: precisamos persistir o contador de tentativas mesmo quando o codigo e invalido. */
    @Override
    @Transactional(noRollbackFor = ApiException.class)
    public void validate(String email, OtpPurpose purpose, Long referenceId, String code, boolean consume) {
        if (email == null || email.isBlank() || code == null || code.isBlank()) {
            throw ApiException.badRequest("Invalid or expired verification code");
        }

        String normalized = email.trim().toLowerCase(Locale.ROOT);
        OtpToken token = repository
                .findFirstByEmailAndPurposeAndReferenceIdAndUsedFalseOrderByIdDesc(normalized, purpose, referenceId)
                .orElseThrow(() -> ApiException.badRequest("Invalid or expired verification code"));

        if (token.getExpiresAt().isBefore(Instant.now())) {
            token.setUsed(true);
            throw ApiException.badRequest("Invalid or expired verification code");
        }

        if (token.getAttempts() >= MAX_ATTEMPTS) {
            token.setUsed(true);
            throw ApiException.badRequest("Too many attempts. Request a new code.");
        }

        boolean matches = MessageDigest.isEqual(
                token.getCode().getBytes(StandardCharsets.UTF_8),
                code.trim().getBytes(StandardCharsets.UTF_8)
        );

        if (!matches) {
            token.setAttempts(token.getAttempts() + 1);
            if (token.getAttempts() >= MAX_ATTEMPTS) {
                token.setUsed(true);
            }
            throw ApiException.badRequest("Invalid or expired verification code");
        }

        if (consume) {
            token.setUsed(true);
        }
    }
}