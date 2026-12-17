package com.ibank;

import com.ibank.config.AppProperties;
import java.math.BigDecimal;
import java.util.List;

/** Fabrica de AppProperties para testes unitarios (sem subir o Spring). */
public final class TestProps {

    private TestProps() {
    }

    public static AppProperties props() {
        return new AppProperties(
                new AppProperties.Jwt("test-secret-test-secret-test-secret-123456", 30, 7),
                new AppProperties.Otp(5, true),
                new AppProperties.Cors(List.of("http://localhost:5173")),
                new AppProperties.Banking(
                        "iBank",
                        "USD",
                        new BigDecimal("500.00"),
                        new BigDecimal("2.50"),
                        new BigDecimal("10000.00"),
                        new BigDecimal("10000.00"),
                        new BigDecimal("2000.00"),
                        new BigDecimal("0.01")
                ),
                new AppProperties.Webauthn(
                        "localhost",
                        "iBank",
                        List.of("http://localhost:5173"),
                        300L
                ),
                new AppProperties.Seed(false, false)
        );
    }
}