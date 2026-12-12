package com.solvians.showcase;

import com.solvians.showcase.certificate.CertificateAssertions;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class AppTest {
    @Test
    void promptsForBothValuesWithPartialOrExtraArguments() {
        for (String[] args : new String[][]{{"1"}, {"1", "2", "3"}}) {
            String[] lines = runInteractive("2\n1\n", args).lines().toArray(String[]::new);
            assertEquals(4, lines.length);
            assertTrue(lines[0].startsWith("Invalid arguments"));
            assertEquals("Enter number of threads:", lines[1]);
            assertEquals("Enter number of certificate updates:", lines[2]);
            CertificateAssertions.assertValidLine(lines[3]);
        }
    }

    @Test
    void promptsForBothValuesAndRetriesInvalidInput() {
        String[] lines = runInteractive("abc\n 2 \n0\n3\n").lines().toArray(String[]::new);
        assertEquals(9, lines.length);
        assertEquals("Enter number of threads:", lines[0]);
        assertEquals("Please enter a whole number from 1 to 64.", lines[1]);
        assertEquals(lines[0], lines[2]);
        assertEquals("Enter number of certificate updates:", lines[3]);
        assertEquals("Please enter a whole number from 1 to 100000.", lines[4]);
        assertEquals(lines[3], lines[5]);
        for (int i = 6; i < lines.length; i++) {
            CertificateAssertions.assertValidLine(lines[i]);
        }
    }

    @Test
    void exitsWithoutGeneratingUpdatesWhenInputEndsEarly() {
        assertEquals(1, runInteractive("", (String[]) null).lines().count());
        assertEquals(1, runInteractive("").lines().count());
        assertEquals(2, runInteractive("2\n").lines().count());
    }

    private String runInteractive(String input, String... args) {
        return runInteractive(new ByteArrayInputStream(input.getBytes()), args);
    }

    @Test
    void reportsInputFailureInsteadOfTreatingItAsEndOfInput() {
        IOException failure = new IOException("read failed");
        InputStream broken = new InputStream() {
            @Override
            public int read() throws IOException {
                throw failure;
            }
        };
        PrintStream original = System.err;
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(errors)) {
            System.setErr(capture);
            assertEquals(1, runInteractive(broken).lines().count());
        } finally {
            System.setErr(original);
        }
        assertTrue(errors.toString().startsWith("Cannot read console input"));
    }

    private String runInteractive(InputStream input, String... args) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output)) {
            System.setIn(input);
            System.setOut(capture);
            App.main(args);
            return output.toString();
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    @ParameterizedTest
    @CsvSource({"65,1", "1,100001", "2147483647,2147483647",
            "abcsefg,null", "10,zzz", "1,1.5", "2147483648,1", "2,2147483648",
            "0,1", "-1,1", "1,0", "1,-1", ",2", "2,", "1,null", "'',2", "2,'  '"})
    void promptsForReplacementsWhenArgumentsAreInvalid(String threads, String count) {
        String[] lines = runInteractive("2\n1\n", threads, count).lines().toArray(String[]::new);
        assertEquals(4, lines.length);
        assertTrue(lines[0].startsWith("Invalid arguments"));
        assertEquals("Enter number of threads:", lines[1]);
        assertEquals("Enter number of certificate updates:", lines[2]);
        CertificateAssertions.assertValidLine(lines[3]);
    }

    @Test
    void retriesOversizedConsoleValues() {
        String[] lines = runInteractive("65\n64\n100001\n1\n").lines().toArray(String[]::new);
        assertEquals(7, lines.length);
        CertificateAssertions.assertValidLine(lines[6]);
    }

    @Test
    void invalidArgumentsWithoutConsoleInputExitCleanly() {
        assertEquals(2, runInteractive("", "abcsefg", null).lines().count());
    }

    @Test
    void printsOnlyRequestedLines() {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output)) {
            System.setOut(capture);
            App.main(new String[]{"3", "10"});
        } finally {
            System.setOut(original);
        }
        assertEquals(10, output.toString().lines().count());
        output.toString().lines().forEach(CertificateAssertions::assertValidLine);
    }
}
