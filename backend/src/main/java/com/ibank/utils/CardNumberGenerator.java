package com.ibank.utils;

import com.ibank.domain.enums.CardBrand;

import java.security.SecureRandom;

/**
 * Gera numeros de cartao ficticios validos no algoritmo de Luhn (somente para demonstracao).
 */
public class CardNumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private CardNumberGenerator() {
    }

    public static String generate(CardBrand brand) {
        String prefix = (brand == CardBrand.VISA) ? "4" : "5";
        StringBuilder sb = new StringBuilder(prefix);
        while (sb.length() < 15) {
            sb.append(RANDOM.nextInt(10));
        }
        sb.append(luhnCheckDigit(sb.toString()));
        return sb.toString();
    }

    public static String mask(String pan) {
        if (pan == null || pan.length() < 8) {
            throw new IllegalArgumentException("PAN invalido para mascaramento");
        }
        return pan.substring(0, 4) + " **** **** " + pan.substring(pan.length() - 4);
    }

    public static boolean isValid(String pan) {
        if (pan == null || pan.length() < 2) {
            return false;
        }
        int sum = 0;
        boolean alt = false;
        for (int i = pan.length() - 1; i >= 0; i--) {
            char c = pan.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            int n = c - '0';
            if (alt) {
                n *= 2;
                if (n > 9) {
                    n -= 9;
                }
            }
            sum += n;
            alt = !alt;
        }
        return sum % 10 == 0;
    }

    private static int luhnCheckDigit(String partial) {
        int sum = 0;
        boolean alt = true;
        for (int i = partial.length() - 1; i >= 0; i--) {
            int n = partial.charAt(i) - '0';
            if (alt) {
                n *= 2;
                if (n > 9) {
                    n -= 9;
                }
            }
            sum += n;
            alt = !alt;
        }
        return (10 - (sum % 10)) % 10;
    }
}
