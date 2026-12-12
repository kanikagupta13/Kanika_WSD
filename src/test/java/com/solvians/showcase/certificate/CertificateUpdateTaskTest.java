package com.solvians.showcase.certificate;

import com.solvians.showcase.isin.IsinGenerator;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CertificateUpdateTaskTest {
    @Test
    void generatesBothEndpointsForEachField() {
        CertificateUpdateTask minimum = new CertificateUpdateTask() {
            @Override
            int nextInt(int origin, int bound) {
                return origin;
            }
        };
        CertificateUpdateTask maximum = new CertificateUpdateTask() {
            @Override
            int nextInt(int origin, int bound) {
                return bound - 1;
            }
        };
        assertEquals("100.00,1000,100.00,1000", minimum.call().split(",", 3)[2]);
        assertEquals("200.00,5000,200.00,10000", maximum.call().split(",", 3)[2]);
    }

    @Test
    void drawsBidAndAskPricesIndependently() {
        CertificateUpdateTask task = new CertificateUpdateTask() {
            private int draw;

            @Override
            int nextInt(int origin, int bound) {
                return origin + ++draw;
            }
        };
        assertEquals("100.01,1002,100.03,1004", task.call().split(",", 3)[2]);
    }

    @Test
    void requestsAnIsinForEachUpdate() {
        IsinGenerator generator = new IsinGenerator() {
            private final Iterator<String> isins = List.of("DE1234567896", "US0378331005").iterator();

            @Override
            public String generate() {
                return isins.next();
            }
        };
        CertificateUpdateTask task = new CertificateUpdateTask(generator);
        assertEquals("DE1234567896", task.call().split(",")[1]);
        assertEquals("US0378331005", task.call().split(",")[1]);
    }

    @Test
    void defaultUpdateUsesCurrentEpochMillis() {
        long before = System.currentTimeMillis();
        String line = new CertificateUpdateTask().call();
        long after = System.currentTimeMillis();
        CertificateAssertions.assertValidLine(line);
        long timestamp = Long.parseLong(line.split(",")[0]);
        assertTrue(timestamp >= before && timestamp <= after);
    }
}
