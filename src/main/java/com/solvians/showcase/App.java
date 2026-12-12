package com.solvians.showcase;

import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        boolean hasBothArgs = args != null && args.length == 2;
        Integer threads = hasBothArgs ? parseCount(args[0], Constants.MAX_THREADS) : null;
        Integer updates = hasBothArgs ? parseCount(args[1], Constants.MAX_UPDATES) : null;

        if (threads == null || updates == null) {
            if (args != null && args.length > 0) {
                System.out.println("Invalid arguments. Enter two whole numbers, threads (1 to "
                        + Constants.MAX_THREADS + ") and updates (1 to " + Constants.MAX_UPDATES + ").");
            }
            Scanner input = new Scanner(System.in);
            threads = readCount(input, "Enter number of threads:", Constants.MAX_THREADS);
            if (threads == null) {
                return;
            }
            updates = readCount(input, "Enter number of certificate updates:", Constants.MAX_UPDATES);
            if (updates == null) {
                return;
            }
        }

        CertificateUpdateGenerator feed = new CertificateUpdateGenerator(threads, updates);
        feed.generateQuotes().forEach(System.out::println);
    }

    private static Integer parseCount(String text, int maximum) {
        if (text == null) {
            return null;
        }
        try {
            int value = Integer.parseInt(text.trim());
            return value > 0 && value <= maximum ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer readCount(Scanner input, String prompt, int maximum) {
        while (true) {
            System.out.println(prompt);
            if (!input.hasNextLine()) {
                if (input.ioException() != null) {
                    System.err.println("Cannot read console input. Please check your input and try again.");
                }
                return null;
            }
            Integer value = parseCount(input.nextLine(), maximum);
            if (value != null) {
                return value;
            }
            System.out.println("Please enter a whole number from 1 to " + maximum + ".");
        }
    }
}
