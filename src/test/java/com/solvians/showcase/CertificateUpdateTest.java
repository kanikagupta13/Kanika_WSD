package com.solvians.showcase;

import com.solvians.showcase.certificate.CertificateAssertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CertificateUpdateTest {
    @Test
    void keepsTheOriginalLine() {
        String line = "1352122280502,DE1234567896,101.23,1000,103.45,1000";
        assertEquals(line, new CertificateUpdate(line).toString());
    }

    @Test
    void starterConstructorProducesAValidUpdate() {
        CertificateAssertions.assertValidLine(new CertificateUpdate().toString());
    }
}
