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
                        new BigDecimal("500.00"),// bônus de boas-vindas
                        new BigDecimal("2.50"),// taxa de transferência externa
                        new BigDecimal("10000.00"),// limite de transferência
                        new BigDecimal("2000.00"),// limite de saque
                        new BigDecimal("0.01")// spread cambial (1%)
                ),
                new AppProperties.Seed(false, false)
        );
    }
}