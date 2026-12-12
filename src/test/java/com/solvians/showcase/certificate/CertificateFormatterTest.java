package com.solvians.showcase.certificate;

import java.sql.Timestamp;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CertificateFormatterTest {
    @Test
    void reproducesReadmeExample() {
        assertEquals("1352122280502,DE1234567896,101.23,1000,103.45,1000",
                CertificateFormatter.format(new Timestamp(1352122280502L), "DE1234567896", 10123, 1000, 10345, 1000));
    }

    @Test
    void formatsInclusivePriceAndSizeLimits() {
        assertEquals("0,DE1234567896,100.00,1000,100.00,1000",
                CertificateFormatter.format(new Timestamp(0), "DE1234567896", CertificateConstants.MIN_PRICE_CENTS,
                        CertificateConstants.MIN_SIZE, CertificateConstants.MIN_PRICE_CENTS, CertificateConstants.MIN_SIZE));
        assertEquals("1,DE1234567896,200.00,5000,200.00,10000",
                CertificateFormatter.format(new Timestamp(1), "DE1234567896", CertificateConstants.MAX_PRICE_CENTS,
                        CertificateConstants.MAX_BID_SIZE, CertificateConstants.MAX_PRICE_CENTS, CertificateConstants.MAX_ASK_SIZE));
    }
}

