package com.solvians.showcase.isin;

import java.util.regex.Pattern;

import static com.solvians.showcase.isin.IsinConstants.*;

public final class IsinCheckDigitCalculator {
    private static final Pattern ISIN_BODY = Pattern.compile(
            "[" + LETTERS + "]{" + ISIN_PREFIX_LENGTH + "}"
            + "[" + ALPHANUMERIC + "]{" + ISIN_SECURITY_ID_LENGTH + "}");

    private IsinCheckDigitCalculator() {
    }

    public static int calculate(String body) {
        if (body == null || !ISIN_BODY.matcher(body).matches()) {
            throw new IllegalArgumentException("Invalid ISIN body: " + body);
        }
        StringBuilder digits = new StringBuilder();
        for (char character : body.toCharArray()) {
            digits.append(Character.digit(character, 36));
        }
        return checkDigit(digits);
    }

    private static int checkDigit(CharSequence digits) {
        int sum = 0;
        boolean doubleDigit = true;
        for (int index = digits.length() - 1; index >= 0; index--) {
            int digit = digits.charAt(index) - '0';
            int value = doubleDigit ? digit * 2 : digit;
            sum += value / 10 + value % 10;
            doubleDigit = !doubleDigit;
        }
        return (10 - sum % 10) % 10;
    }
}
