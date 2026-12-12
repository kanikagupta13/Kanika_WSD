package com.solvians.showcase.certificate;

import com.solvians.showcase.isin.IsinCheckDigitCalculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class CertificateAssertions {
    private CertificateAssertions() {
    }

    public static void assertValidLine(String line) {
        String[] fields = line.split(",", -1);
        assertEquals(6, fields.length);
        assertTrue(fields[0].matches("[0-9]+"));
        assertTrue(fields[1].matches("[A-Z]{2}[A-Z0-9]{9}[0-9]"));
        assertEquals(IsinCheckDigitCalculator.calculate(fields[1].substring(0, 11)),
                fields[1].charAt(11) - '0', line);
        assertTrue(fields[2].matches("1[0-9]{2}[.][0-9]{2}|200[.]00"));
        assertTrue(fields[4].matches("1[0-9]{2}[.][0-9]{2}|200[.]00"));
        int bid = Integer.parseInt(fields[3]);
        int ask = Integer.parseInt(fields[5]);
        assertTrue(bid >= 1000 && bid <= 5000);
        assertTrue(ask >= 1000 && ask <= 10000);
    }
}
