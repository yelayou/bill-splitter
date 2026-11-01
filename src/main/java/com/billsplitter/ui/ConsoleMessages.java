package com.billsplitter.ui;

/**
 * Prints console messages in a color that matches their meaning, using the Aura terminal theme:
 * mint for success, coral for errors, peach for warnings, bold violet for headings, pink for menu
 * option numbers, gray for hints, and the terminal's default color for info and prompts.
 * <p>
 * Success, error and warning messages also start with an icon ({@code ✔}, {@code ✖}, {@code ⚠}),
 * so their meaning is clear even where colors are not shown.
 * <p>
 * Colors use ANSI escape codes: special character sequences that most terminals
 * (IntelliJ's console, macOS Terminal, iTerm2, Windows Terminal) read as "switch color" instead of
 * printing them. The codes here are 24-bit "truecolor" codes ({@code ESC[38;2;R;G;Bm}), so the app
 * shows the exact Aura colors whatever theme the terminal uses. A color stays on until it is
 * switched off, so every colored message ends with {@code RESET}; without it, the color would leak
 * into the next prompt.
 * <p>
 * The palette is bright, so it reads best on a dark background.
 * <p>
 * Most message types have two methods: one that returns the colored text (easy to test with
 * {@code assertEquals}) and one that prints it. {@link #hint(String)} only returns text, because
 * hints are shown as prompts through {@link ConsoleInput#readLine(String)}.
 */
public final class ConsoleMessages {

    /** Aura mint {@code #61ffca} (97, 255, 202): success messages. */
    private static final String SUCCESS_COLOR = "\u001B[38;2;97;255;202m";

    /** Aura coral {@code #ff6767} (255, 103, 103): error messages. */
    private static final String ERROR_COLOR = "\u001B[38;2;255;103;103m";

    /** Aura peach {@code #ffca85} (255, 202, 133): warning messages. */
    private static final String WARNING_COLOR = "\u001B[38;2;255;202;133m";

    /** Bold ({@code ESC[1m}) plus Aura violet {@code #a277ff} (162, 119, 255): section headings. */
    private static final String HEADING_STYLE = "\u001B[1m\u001B[38;2;162;119;255m";

    /** Aura pink {@code #f694ff} (246, 148, 255): menu option numbers, brighter than the headings. */
    private static final String OPTION_COLOR = "\u001B[38;2;246;148;255m";

    /**
     * Gray {@code #888888} (136, 136, 136): hints. Aura's own gray {@code #4d4d4d} is too dark
     * to read on its background, so this matches the palette's label gray instead.
     */
    private static final String HINT_COLOR = "\u001B[38;2;136;136;136m";

    /** Icon before every success message. */
    private static final String SUCCESS_ICON = "✔ ";

    /** Icon before every error message. */
    private static final String ERROR_ICON = "✖ ";

    /** Icon before every warning message. */
    private static final String WARNING_ICON = "⚠ ";

    /** Indent before each menu option, so options sit under their section label. */
    private static final String OPTION_INDENT = "  ";

    /** ANSI code that switches back to the terminal's default color and turns bold off. */
    private static final String RESET = "\u001B[0m";

    // Utility class: only static methods, so no instances.
    private ConsoleMessages() {
    }

    /**
     * Wraps a message in a color code and a reset code.
     *
     * @param color   the ANSI code to start with, for example {@code SUCCESS_COLOR}
     * @param message the text to color
     * @return the colored text, ending with {@code RESET}
     */
    private static String colorize(String color, String message) {
        return color + message + RESET;
    }

    /**
     * Colors a success message mint, after a check mark, for example "✔ Group created".
     *
     * @param message the text to color
     * @return the icon and message in mint, followed by the reset code
     */
    public static String success(String message) {
        return colorize(SUCCESS_COLOR, SUCCESS_ICON + message);
    }

    /**
     * Colors an error message coral, after a cross, for invalid input or a rejected action.
     *
     * @param message the text to color
     * @return the icon and message in coral, followed by the reset code
     */
    public static String error(String message) {
        return colorize(ERROR_COLOR, ERROR_ICON + message);
    }

    /**
     * Colors a warning message peach, after a warning sign, for when nothing failed but there is
     * nothing to do, for example "⚠ No expenses yet".
     *
     * @param message the text to color
     * @return the icon and message in peach, followed by the reset code
     */
    public static String warning(String message) {
        return colorize(WARNING_COLOR, WARNING_ICON + message);
    }

    /**
     * Styles a heading in bold violet, for example the breadcrumb "DUTCHI / WEEKEND TRIP"
     * or the section label "ACTIONS".
     *
     * @param message the heading text
     * @return the heading in bold violet, followed by the reset code
     */
    public static String heading(String message) {
        return colorize(HEADING_STYLE, message);
    }

    /**
     * Formats one menu option, indented, with a pink number and a plain label, for example
     * "  1. Create group" with only "1." in pink.
     *
     * @param number the number the user types to choose this option
     * @param label  what the option does
     * @return the indent, the pink number and its dot, a space, then the label in the default color
     */
    public static String option(int number, String label) {
        return OPTION_INDENT + colorize(OPTION_COLOR, number + ".") + " " + label;
    }

    /**
     * Colors a hint gray, for low-priority text such as "Press Enter to continue...".
     *
     * @param message the text to color
     * @return the message in gray, followed by the reset code
     */
    public static String hint(String message) {
        return colorize(HINT_COLOR, message);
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
     * Prints a success message in mint, followed by a new line.
     *
     * @param message the text to print
     */
    public static void printSuccess(String message) {
        System.out.println(success(message));
    }

    /**
     * Prints an error message in coral, followed by a new line.
     *
     * @param message the text to print
     */
    public static void printError(String message) {
        System.out.println(error(message));
    }

    /**
     * Prints a warning message in peach, followed by a new line.
     *
     * @param message the text to print
     */
    public static void printWarning(String message) {
        System.out.println(warning(message));
    }

    /**
     * Prints a section heading in bold violet, followed by a new line.
     *
     * @param message the heading text
     */
    public static void printHeading(String message) {
        System.out.println(heading(message));
    }

    /**
     * Prints one menu option with a pink number, followed by a new line.
     *
     * @param number the number the user types to choose this option
     * @param label  what the option does
     */
    public static void printOption(int number, String label) {
        System.out.println(option(number, label));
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
     * for example {@code Enter your choice: }.
     *
     * @param message the prompt text
     */
    public static void printPrompt(String message) {
        System.out.print(info(message));
    }
}
