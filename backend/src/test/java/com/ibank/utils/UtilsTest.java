package com.ibank.utils;

import static org.assertj.core.api.Assertions.assertThat;

import com.ibank.domain.enums.CardBrand;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class UtilsTest {

    @Test
    void interest_oneYearAtSixPercent_isSixPercentOfPrincipal() {
        BigDecimal interest = InterestCalculator.interest(
                new BigDecimal("1000.00"),
                new BigDecimal("6.00"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1)
        );
        assertThat(interest).isEqualByComparingTo("60.00");
    }

    @Test
    void interest_sameDayOrInvertedRange_isZero() {
        LocalDate day = LocalDate.of(2025, 5, 10);
        assertThat(InterestCalculator.interest(new BigDecimal("500"), new BigDecimal("5"), day, day))
                .isEqualByComparingTo("0.00");
        assertThat(InterestCalculator.interest(new BigDecimal("500"), new BigDecimal("5"), day, day.minusDays(10)))
                .isEqualByComparingTo("0.00");
    }

    @Test
    void cardNumber_generatedVisaIsLuhnValidWithExpectedShape() {
        for (int i = 0; i < 50; i++) {
            String pan = CardNumberGenerator.generate(CardBrand.VISA);
            assertThat(pan).hasSize(16).startsWith("4");
            assertThat(CardNumberGenerator.isValid(pan)).isTrue();
        }
    }

    @Test
    void cardNumber_generatedMastercardStartsWithFive() {
        String pan = CardNumberGenerator.generate(CardBrand.MASTERCARD);
        assertThat(pan).hasSize(16).startsWith("5");
        assertThat(CardNumberGenerator.isValid(pan)).isTrue();
    }

    @Test
    void cardNumber_maskKeepsFirstAndLastFourDigits() {
        assertThat(CardNumberGenerator.mask("4111111111111111")).isEqualTo("4111 **** **** 1111");
    }

    @Test
    void cardNumber_luhnRejectsInvalidNumber() {
        assertThat(CardNumberGenerator.isValid("4111111111111112")).isFalse();
    }
}
