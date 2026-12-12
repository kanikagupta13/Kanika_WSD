package com.solvians.showcase.isin;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class IsinCheckDigitCalculatorTest {
    @ParameterizedTest
    @ValueSource(strings = {"DE1234567896", "US0378331005", "GB0002634946", "US5949181045", "US02079K3059", "US88160R1014", "US30303M1027", "US0231351067", "US67066G1040"})
    void knownCheckDigits(String isin) {
        assertEquals(isin.charAt(11) - '0', IsinCheckDigitCalculator.calculate(isin.substring(0, 11)));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "DE12345678", "DE1234567896", "1E123456789", "de123456789", "DE12345678!"})
    void rejectsInvalidBodies(String body) {
        assertThrows(IllegalArgumentException.class, () -> IsinCheckDigitCalculator.calculate(body));
    }
}
