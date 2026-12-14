package com.ibank.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
/** Juros simples: principal * taxa(% a.a.) * dias / (100 * 365). */
public final class InterestCalculator {
    private InterestCalculator() {}
    public static BigDecimal interest(BigDecimal principal, BigDecimal annualRatePct, LocalDate from,
                                      LocalDate to) {
        long days = Math.max(0, ChronoUnit.DAYS.between(from, to));
        return principal.multiply(annualRatePct)
                .multiply(BigDecimal.valueOf(days))
                .divide(BigDecimal.valueOf(36500), 2, RoundingMode.HALF_UP);
    }
}
