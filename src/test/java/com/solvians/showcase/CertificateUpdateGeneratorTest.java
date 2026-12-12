package com.solvians.showcase;

import com.solvians.showcase.certificate.CertificateAssertions;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CertificateUpdateGeneratorTest {
    @ParameterizedTest
    @CsvSource({"65,1", "1,100001", "2147483647,2147483647"})
    void rejectsExcessiveCountsBeforeAllocatingWork(int threads, int updates) {
        assertThrows(IllegalArgumentException.class, () -> new CertificateUpdateGenerator(threads, updates));
    }

    @Test
    void acceptsMaximumCountsAndCollectsThePartialLastBatch() {
        CertificateUpdateGenerator generator = new CertificateUpdateGenerator(64, 100_000, () -> "line");
        assertEquals(100_000, generator.generateQuotes().count());
    }

    @ParameterizedTest
    @CsvSource({"0,1", "-1,1", "1,0", "1,-1"})
    void rejectsNonPositiveCountsBeforeStartingWorkers(int threads, int updates) {
        assertThrows(IllegalArgumentException.class, () -> new CertificateUpdateGenerator(threads, updates));
    }

    @Test
    void concurrentUpdatesAreAllValid() {
        new CertificateUpdateGenerator(8, 1000).generateQuotes()
                .forEach(update -> CertificateAssertions.assertValidLine(update.toString()));
    }

    @Test
    void countIsTotalAcrossWorkers() {
        assertEquals(100, new CertificateUpdateGenerator(10, 100).generateQuotes().count());
        assertEquals(1, new CertificateUpdateGenerator(5, 1).generateQuotes().count());
    }

    @Test
    @Timeout(10)
    void usesRequestedConcurrencyAndStopsWorkers() throws InterruptedException {
        Set<Thread> workers = ConcurrentHashMap.newKeySet();
        CountDownLatch started = new CountDownLatch(2);
        CertificateUpdateGenerator generator = new CertificateUpdateGenerator(2, 8, () -> {
            workers.add(Thread.currentThread());
            started.countDown();
            assertTrue(started.await(5, TimeUnit.SECONDS));
            return "line";
        });
        assertEquals(8, generator.generateQuotes().count());
        assertEquals(2, workers.size());
        for (Thread worker : workers) {
            assertStopped(worker);
        }
    }

    private static void assertStopped(Thread worker) throws InterruptedException {
        worker.join(2000);
        assertFalse(worker.isAlive(), "Executor worker still running");
    }

    @Test
    void retainsWorkerFailureAndStopsWorker() throws InterruptedException {
        AtomicReference<Thread> worker = new AtomicReference<>();
        Exception cause = new Exception("failed");
        CertificateUpdateGenerator generator = new CertificateUpdateGenerator(1, 1, () -> {
            worker.set(Thread.currentThread());
            throw cause;
        });
        assertSame(cause, assertThrows(IllegalStateException.class, generator::generateQuotes).getCause());
        assertStopped(worker.get());
    }

    @Test
    @Timeout(10)
    void restoresInterruptStatusAndStopsActiveWorker() throws InterruptedException {
        Thread caller = Thread.currentThread();
        AtomicReference<Thread> worker = new AtomicReference<>();
        CountDownLatch blocked = new CountDownLatch(1);
        CertificateUpdateGenerator generator = new CertificateUpdateGenerator(1, 1, () -> {
            worker.set(Thread.currentThread());
            caller.interrupt();
            blocked.await();
            return "line";
        });
        boolean wasInterrupted;
        try {
            IllegalStateException error = assertThrows(IllegalStateException.class, generator::generateQuotes);
            assertInstanceOf(InterruptedException.class, error.getCause());
        } finally {
            wasInterrupted = Thread.interrupted();
            try {
                assertStopped(worker.get());
            } finally {
                blocked.countDown();
            }
        }
        assertTrue(wasInterrupted, "The generator should restore the caller's interrupt status");
    }
}
