package com.solvians.showcase.isin;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IsinGeneratorTest {
    @Test
    void generatedIsinsVary() {
        IsinGenerator generator = new IsinGenerator();
        assertEquals(1000, java.util.stream.Stream.generate(generator::generate)
                .limit(1000).distinct().count());
    }

    @Test
    void generatedIsinsPassIndependentLuhnValidation() {
        IsinGenerator generator = new IsinGenerator();
        for (int i = 0; i < 100; i++) {
            String isin = generator.generate();
            assertTrue(isin.matches("[A-Z]{2}[A-Z0-9]{9}[0-9]"));
            assertEquals(0, luhnSum(isin) % 10, isin);
        }
    }

    private int luhnSum(String isin) {
        StringBuilder digits = new StringBuilder();
        for (char c : isin.toCharArray()) {
            digits.append(c >= 'A' ? c - 'A' + 10 : c - '0');
        }
        digits.reverse();
        int sum = 0;
        for (int i = 0; i < digits.length(); i++) {
            int value = (digits.charAt(i) - '0') * (1 + i % 2);
            sum += value > 9 ? value - 9 : value;
        }
        return sum;
    }
}
