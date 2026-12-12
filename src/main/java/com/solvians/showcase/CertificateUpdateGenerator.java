package com.solvians.showcase;

import com.solvians.showcase.certificate.CertificateUpdateTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

public class CertificateUpdateGenerator {
    private final int threads;
    private final int quotes;
    private final Callable<String> task;

    public CertificateUpdateGenerator(int threads, int quotes) {
        this(threads, quotes, new CertificateUpdateTask());
    }

    CertificateUpdateGenerator(int threads, int quotes, Callable<String> task) {
        if (threads <= 0 || quotes <= 0) {
            throw new IllegalArgumentException("Threads and updates must both be positive");
        }
        if (threads > Constants.MAX_THREADS || quotes > Constants.MAX_UPDATES) {
            throw new IllegalArgumentException("Maximum " + Constants.MAX_THREADS
                    + " threads and " + Constants.MAX_UPDATES + " updates per run");
        }
        this.threads = Math.min(threads, quotes);
        this.quotes = quotes;
        this.task = task;
    }

    public Stream<CertificateUpdate> generateQuotes() {
        // Java 11 requires explicit executor cleanup in finally.
        //noinspection resource
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            List<CertificateUpdate> updates = new ArrayList<>(quotes);
            while (updates.size() < quotes) {
                int count = Math.min(Constants.BATCH_SIZE, quotes - updates.size());
                List<Future<String>> batch = executor.invokeAll(Collections.nCopies(count, task));
                for (Future<String> result : batch) {
                    updates.add(new CertificateUpdate(result.get()));
                }
            }
            return updates.stream();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Generation interrupted", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Certificate generation failed", e.getCause());
        } finally {
            // invokeAll waits for completion or cancels unfinished tasks on interruption.
            executor.shutdown();
        }
    }

}
