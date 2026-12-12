package com.solvians.showcase.certificate;

import com.solvians.showcase.isin.IsinGenerator;

import java.sql.Timestamp;
import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;

import static com.solvians.showcase.certificate.CertificateConstants.*;

public class CertificateUpdateTask implements Callable<String> {
    private final IsinGenerator isinGenerator;

    public CertificateUpdateTask() {
        this(new IsinGenerator());
    }

    CertificateUpdateTask(IsinGenerator isinGenerator) {
        this.isinGenerator = isinGenerator;
    }

    @Override
    public String call() {
        return CertificateFormatter.format(new Timestamp(System.currentTimeMillis()), isinGenerator.generate(),
                generatePriceCents(), randomInclusive(MIN_SIZE, MAX_BID_SIZE),
                generatePriceCents(), randomInclusive(MIN_SIZE, MAX_ASK_SIZE));
    }

    private int generatePriceCents() {
        return randomInclusive(MIN_PRICE_CENTS, MAX_PRICE_CENTS);
    }

    private int randomInclusive(int min, int max) {
        return nextInt(min, max + 1);
    }

    int nextInt(int origin, int bound) {
        return ThreadLocalRandom.current().nextInt(origin, bound);
    }
}
