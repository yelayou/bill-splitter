package com.billsplitter.util;

import java.util.Locale;

/**
 * Converts between cents ({@code long}) and display strings such as {@code $12.50}.
 * <p>
 * All money in the app is stored as whole cents, so this is the only place
 * that deals with the decimal point.
 */
public final class MoneyFormatter {

    /**
     * Accepted input: 1–9 digits, optionally followed by a dot and 1–2 digits.
     * Examples: "12", "12.5", "12.50". The 9-digit cap keeps the value far below
     * {@code Long.MAX_VALUE}, so the parsing below can never overflow.
     */
    private static final String AMOUNT_PATTERN = "\\d{1,9}(\\.\\d{1,2})?";

    /** Utility class: no instances. */
    private MoneyFormatter() {
    }

    /**
     * Formats cents as dollars, for example {@code 1250 -> "$12.50"},
     * {@code -500 -> "-$5.00"}, {@code 123456 -> "$1,234.56"}.
     *
     * @param cents the amount in cents; may be negative
     * @return the formatted amount
     */
    public static String format(long cents) {
        String sign = cents < 0 ? "-" : "";
        // Take abs of each part instead of abs(cents): Math.abs(Long.MIN_VALUE) overflows.
        long dollars = Math.abs(cents / 100);
        long remainder = Math.abs(cents % 100);
        // Locale.CANADA (English Canada) so the thousands separator is always ","
        // whatever the computer's settings.
        return String.format(Locale.CANADA, "%s$%,d.%02d", sign, dollars, remainder);
    }

    /**
     * Checks whether text is a valid, non-negative amount such as "12", "12.5", "$12.50".
     *
     * @param text the user's input
     * @return {@code true} if {@link #parse(String)} will accept it
     */
    public static boolean isValid(String text) {
        return text != null && clean(text).matches(AMOUNT_PATTERN);
    }

    /**
     * Converts a dollar amount typed by the user into cents, for example
     * {@code "12.5" -> 1250}. A leading "$" and surrounding spaces are allowed.
     *
     * @param text the user's input
     * @return the amount in cents (never negative)
     * @throws IllegalArgumentException if the text is not a valid amount
     */
    public static long parse(String text) {
        // Validate before parsing, so Long.parseLong below can never throw.
        if (!isValid(text)) {
            throw new IllegalArgumentException(
                    "Invalid amount: \"" + text + "\". Use a format like 12 or 12.50.");
        }
        String[] parts = clean(text).split("\\.");
        long dollars = Long.parseLong(parts[0]);
        long cents = 0;
        if (parts.length == 2) {
            // Pad "5" to "50" so "12.5" means 12 dollars 50 cents, not 5 cents.
            String centsText = parts[1].length() == 1 ? parts[1] + "0" : parts[1];
            cents = Long.parseLong(centsText);
        }
        return dollars * 100 + cents;
    }

    /**
     * Trims spaces and removes one leading "$".
     *
     * @param text non-null user input
     * @return the cleaned text
     */
    private static String clean(String text) {
        String trimmed = text.trim();
        return trimmed.startsWith("$") ? trimmed.substring(1).trim() : trimmed;
    }
}
