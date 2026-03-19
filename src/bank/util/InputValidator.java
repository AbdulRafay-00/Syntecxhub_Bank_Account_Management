package bank.util;

import java.util.Scanner;

/** Utility class for safe console input. */
public class InputValidator {

    private InputValidator() {}   // utility class — no instantiation

    /**
     * Reads a non-blank string from the console.
     */
    public static String readString(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("  ⚠ Input cannot be empty. Please try again.");
        }
    }

    /**
     * Reads a positive double from the console.
     */
    public static double readPositiveDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            try {
                double value = Double.parseDouble(raw);
                if (value > 0) return value;
                System.out.println("  ⚠ Amount must be greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Invalid number. Please enter a valid amount.");
            }
        }
    }

    /**
     * Reads a non-negative double (allows 0 for initial deposit).
     */
    public static double readNonNegativeDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            try {
                double value = Double.parseDouble(raw);
                if (value >= 0) return value;
                System.out.println("  ⚠ Amount cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Invalid number. Please enter a valid amount.");
            }
        }
    }

    /**
     * Reads an integer within a given range.
     */
    public static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) return value;
                System.out.printf("  ⚠ Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Invalid input. Please enter a number.");
            }
        }
    }
}
