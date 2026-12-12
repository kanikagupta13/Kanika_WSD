package com.solvians.showcase.certificate;

import java.math.BigDecimal;
import java.sql.Timestamp;

public final class CertificateFormatter {
    private CertificateFormatter() {
    }

    public static String format(Timestamp timestamp, String isin, int bidCents, int bidSize, int askCents, int askSize) {
        return String.join(",", Long.toString(timestamp.getTime()), isin,
                price(bidCents), Integer.toString(bidSize), price(askCents), Integer.toString(askSize));
    }

    private static String price(int cents) {
        return BigDecimal.valueOf(cents, 2).toPlainString();
    }
}
