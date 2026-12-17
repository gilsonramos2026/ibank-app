package com.ibank.config;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Propriedades tipadas do prefixo "app" (application.yml). */
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Jwt jwt,
        Otp otp,
        Cors cors,
        Banking banking,
        Webauthn webauthn,
        Seed seed
) {

    public record Jwt(
            String secret,
            long accessExpirationMinutes,
            long refreshExpirationDays
    ) {}

    public record Otp(
            int expirationMinutes,
            boolean exposeInResponse
    ) {}

    public record Cors(
            List<String> allowedOrigins
    ) {}

    public record Banking(
            String bankName,
            String defaultCurrency,
            BigDecimal welcomeBonus,
            BigDecimal externalTransferFee,
            BigDecimal transferLimit,
            BigDecimal depositLimit,
            BigDecimal withdrawalLimit,
            BigDecimal exchangeSpread
    ) {}

    public record Webauthn(
            String rpId,
            String rpName,
            List<String> allowedOrigins,
            long challengeTtlSeconds
    ) {}

    public record Seed(
            boolean reference,
            boolean demo
    ) {}
}