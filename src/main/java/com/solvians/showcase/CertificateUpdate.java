package com.solvians.showcase;

import com.solvians.showcase.certificate.CertificateUpdateTask;

public final class CertificateUpdate {
    private final String line;

    public CertificateUpdate() {
        this(new CertificateUpdateTask().call());
    }

    CertificateUpdate(String line) {
        this.line = line;
    }

    @Override
    public String toString() {
        return line;
    }
}
