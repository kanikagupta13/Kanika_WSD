package com.solvians.showcase.isin;

import java.util.concurrent.ThreadLocalRandom;

import static com.solvians.showcase.isin.IsinConstants.*;

public class IsinGenerator {
    public String generate() {
        String body = randomCharacters(LETTERS, ISIN_PREFIX_LENGTH)
                + randomCharacters(ALPHANUMERIC, ISIN_SECURITY_ID_LENGTH);
        return body + IsinCheckDigitCalculator.calculate(body);
    }

    private String randomCharacters(String alphabet, int count) {
        StringBuilder result = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            result.append(alphabet.charAt(ThreadLocalRandom.current().nextInt(alphabet.length())));
        }
        return result.toString();
    }
}
