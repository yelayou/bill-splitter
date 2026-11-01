package com.billsplitter.ui;

import java.util.List;

/**
 * The shared layout of every DUTCHI screen: the boxed banner, a header with a breadcrumb
 * and a rule, upper-case section labels, and summary lines with the value pushed to the right.
 * <pre>
 * DUTCHI / WEEKEND TRIP / BALANCES
 * ────────────────────────────────────────────────
 * TOTAL GROUP EXPENSES                     $450.00
 * </pre>
 * Like {@link ConsoleMessages}, each layout piece has a method that returns plain text
 * (easy to test) and one that prints it with colors. Widths are always worked out on the
 * plain text first, then the color is added, because invisible color codes would otherwise
 * count as characters and shift the alignment.
 */
public final class Screen {

    /** The app name shown in the banner and at the start of every breadcrumb. */
    public static final String APP_NAME = "DUTCHI";

    /** The line under the app name in the banner. */
    public static final String TAGLINE = "Shared expense tracker";

    /** Width of the header rule and summary lines, in characters. */
    public static final int WIDTH = 48;

    /** Separator between the parts of a breadcrumb, for example "DUTCHI / WEEKEND TRIP". */
    private static final String CRUMB_SEPARATOR = " / ";

    /** Inner width of the banner box (between the ║ edges). */
    private static final int BANNER_INNER_WIDTH = WIDTH - 4;

    // Utility class: only static methods, so no instances.
    private Screen() {
    }

    /**
     * Builds the boxed app banner shown once at start-up.
     *
     * @return the four lines of the banner
     */
    public static List<String> banner() {
        String edge = "═".repeat(BANNER_INNER_WIDTH);
        return List.of(
                "╔" + edge + "╗",
                "║" + center(APP_NAME, BANNER_INNER_WIDTH) + "║",
                "║" + center(TAGLINE, BANNER_INNER_WIDTH) + "║",
                "╚" + edge + "╝");
    }

    /**
     * Prints the app banner in bold violet.
     */
    public static void printBanner() {
        for (String line : banner()) {
            ConsoleMessages.printHeading(line);
        }
    }

    /**
     * Builds a breadcrumb that starts with the app name, in upper case,
     * for example {@code breadcrumb("Weekend trip", "Balances")} gives "DUTCHI / WEEKEND TRIP / BALANCES".
     *
     * @param parts the places after the app name, from widest to narrowest
     * @return the breadcrumb text
     */
    public static String breadcrumb(String... parts) {
        StringBuilder crumb = new StringBuilder(APP_NAME);
        for (String part : parts) {
            crumb.append(CRUMB_SEPARATOR).append(part.toUpperCase());
        }
        return crumb.toString();
    }

    /**
     * Prints a screen header: a blank line, the breadcrumb in bold violet, and a gray rule.
     *
     * @param parts the places after the app name, for example the group name, then "Balances"
     */
    public static void printHeader(String... parts) {
        ConsoleMessages.printInfo();
        ConsoleMessages.printHeading(breadcrumb(parts));
        ConsoleMessages.printInfo(ConsoleMessages.hint(rule()));
    }

    /**
     * Prints a screen header with a label on the right, for example "DUTCHI ... HOME".
     *
     * @param rightLabel the label pushed to the right edge, shown in gray
     */
    public static void printHeaderWithLabel(String rightLabel) {
        ConsoleMessages.printInfo();
        // Measure the plain text, then add the colors, so the label lands exactly on the edge.
        String gap = " ".repeat(gapWidth(APP_NAME, rightLabel.toUpperCase()));
        ConsoleMessages.printInfo(ConsoleMessages.heading(APP_NAME) + gap
                + ConsoleMessages.hint(rightLabel.toUpperCase()));
        ConsoleMessages.printInfo(ConsoleMessages.hint(rule()));
    }

    /**
     * Builds the horizontal rule under a header.
     *
     * @return {@link #WIDTH} light horizontal box-drawing characters
     */
    public static String rule() {
        return "─".repeat(WIDTH);
    }

    /**
     * Prints a section label, such as "ACTIONS" or "MEMBERS", in bold violet after a blank line.
     *
     * @param title the section name; printed in upper case
     */
    public static void printSection(String title) {
        ConsoleMessages.printInfo();
        ConsoleMessages.printHeading(title.toUpperCase());
    }

    /**
     * Builds a summary line with the label on the left and the value on the right edge,
     * for example "Total expenses                         $450.00".
     *
     * @param label what the value is
     * @param value the value, usually an amount or a count
     * @return the line, {@link #WIDTH} characters long unless the text is longer
     */
    public static String summaryLine(String label, String value) {
        return label + " ".repeat(gapWidth(label, value)) + value;
    }

    /**
     * Prints a summary line in the default color.
     *
     * @param label what the value is
     * @param value the value, usually an amount or a count
     */
    public static void printSummaryLine(String label, String value) {
        ConsoleMessages.printInfo(summaryLine(label, value));
    }

    /**
     * Prints a box table line by line, in the default color.
     *
     * @param table the table to print
     */
    public static void printTable(BoxTable table) {
        for (String line : table.render()) {
            ConsoleMessages.printInfo(line);
        }
    }

    /**
     * Works out how many spaces fill the line between a left and a right text.
     *
     * @param left  the text at the start of the line
     * @param right the text at the end of the line
     * @return the number of spaces; at least 1, so long texts never touch
     */
    private static int gapWidth(String left, String right) {
        return Math.max(1, WIDTH - left.length() - right.length());
    }

    /**
     * Centers text in a field of spaces.
     *
     * @param text  the text to center
     * @param width the field width
     * @return the centered text; on an odd gap, the extra space goes on the right
     */
    private static String center(String text, int width) {
        int space = Math.max(0, width - text.length());
        return " ".repeat(space / 2) + text + " ".repeat(space - space / 2);
    }
}
