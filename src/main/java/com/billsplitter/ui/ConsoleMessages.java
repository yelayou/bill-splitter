package com.billsplitter.ui;

/**
 * Prints console messages in a color that matches their meaning:
 * green for success, red for errors, yellow for warnings, and plain text for info and prompts.
 * <p>
 * Colors use ANSI escape codes: special character sequences that most terminals
 * (IntelliJ's console, macOS Terminal, Windows Terminal) read as "switch color" instead of
 * printing them. A color stays on until it is switched off, so every colored message ends with
 * {@code RESET}; without it, the color would leak into the next prompt.
 * <p>
 * Each message type has two methods: one that returns the colored text (easy to test with
 * {@code assertEquals}) and one that prints it.
 */
public final class ConsoleMessages {

    /** ANSI code that switches the text color to green. */
    private static final String GREEN = "\u001B[32m";

    /** ANSI code that switches the text color to red. */
    private static final String RED = "\u001B[31m";

    /** ANSI code that switches the text color to yellow. */
    private static final String YELLOW = "\u001B[33m";

    /** ANSI code that switches back to the terminal's default color. */
    private static final String RESET = "\u001B[0m";

    // Utility class: only static methods, so no instances.
    private ConsoleMessages() {
    }

    /**
     * Wraps a message in a color code and a reset code.
     *
     * @param color   the ANSI code to start with, for example {@code GREEN}
     * @param message the text to color
     * @return the colored text, ending with {@code RESET}
     */
    private static String colorize(String color, String message) {
        return color + message + RESET;
    }

    /**
     * Colors a success message green, for example "Group created".
     *
     * @param message the text to color
     * @return the message in green, followed by the reset code
     */
    public static String success(String message) {
        return colorize(GREEN, message);
    }

    /**
     * Colors an error message red, for invalid input or a rejected action.
     *
     * @param message the text to color
     * @return the message in red, followed by the reset code
     */
    public static String error(String message) {
        return colorize(RED, message);
    }

    /**
     * Colors a warning message yellow, for when nothing failed but there is nothing to do,
     * for example "No expenses yet".
     *
     * @param message the text to color
     * @return the message in yellow, followed by the reset code
     */
    public static String warning(String message) {
        return colorize(YELLOW, message);
    }

    /**
     * Returns an info message unchanged: menus, headings and summaries stay in the default color.
     *
     * @param message the text
     * @return the same text, with no color codes
     */
    public static String info(String message) {
        return message;
    }

    /**
     * Prints a success message in green, followed by a new line.
     *
     * @param message the text to print
     */
    public static void printSuccess(String message) {
        System.out.println(success(message));
    }

    /**
     * Prints an error message in red, followed by a new line.
     *
     * @param message the text to print
     */
    public static void printError(String message) {
        System.out.println(error(message));
    }

    /**
     * Prints a warning message in yellow, followed by a new line.
     *
     * @param message the text to print
     */
    public static void printWarning(String message) {
        System.out.println(warning(message));
    }

    /**
     * Prints an info message in the default color, followed by a new line.
     *
     * @param message the text to print
     */
    public static void printInfo(String message) {
        System.out.println(info(message));
    }

    /**
     * Prints an empty line to separate sections, such as before a menu heading.
     */
    public static void printInfo() {
        System.out.println();
    }

    /**
     * Prints a prompt <em>without</em> a new line, so the user types on the same line,
     * for example {@code Choose an option: }.
     *
     * @param message the prompt text
     */
    public static void printPrompt(String message) {
        System.out.print(info(message));
    }
}
