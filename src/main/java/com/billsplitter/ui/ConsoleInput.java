package com.billsplitter.ui;

import com.billsplitter.util.MoneyFormatter;

import java.util.Scanner;

/**
 * Reads and validates user input from the console so bad input never crashes the app.
 */
public class ConsoleInput {

    /** The text shown when waiting for the user to press Enter. */
    private static final String CONTINUE_PROMPT = "Press Enter to continue...";

    /** The single Scanner reading System.in; shared by all menus. */
    private final Scanner scanner;

    /**
     * Creates console input on top of an existing Scanner.
     *
     * @param scanner the Scanner to read from (normally {@code new Scanner(System.in)})
     */
    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Prints a prompt and reads one line.
     *
     * @param prompt the text shown before the cursor
     * @return the line typed by the user, trimmed
     * @throws IllegalStateException if the input stream is closed (for example Ctrl+D)
     */
    public String readLine(String prompt) {
        ConsoleMessages.printPrompt(prompt);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Input closed.");
        }
        return scanner.nextLine().trim();
    }

    /**
     * Asks for a whole number until the user types one between {@code min} and {@code max}.
     *
     * @param prompt the text shown before the cursor
     * @param min    smallest accepted value
     * @param max    largest accepted value
     * @return the number typed by the user
     */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            // Validate before parsing: 1–9 digits always fit in an int, so parseInt cannot throw.
            if (text.matches("\\d{1,9}")) {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
            }
            ConsoleMessages.printError("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    /**
     * Asks for text until the user types something that is not blank.
     *
     * @param prompt the text shown before the cursor
     * @return the non-blank, trimmed text
     */
    public String readNonBlank(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.isEmpty()) {
                return text;
            }
            ConsoleMessages.printError("This cannot be empty.");
        }
    }

    /**
     * Asks a yes/no question until the user types y, yes, n or no (any case).
     *
     * @param prompt the question, for example "Delete it? (y/n): "
     * @return {@code true} for yes, {@code false} for no
     */
    public boolean readYesNo(String prompt) {
        while (true) {
            String text = readLine(prompt).toLowerCase();
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            ConsoleMessages.printError("Please enter y or n.");
        }
    }

    /**
     * Asks for a dollar amount until the user types a valid one, such as "12" or "12.50".
     *
     * @param prompt the text shown before the cursor
     * @return the amount in cents (0 or more)
     */
    public long readAmount(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return MoneyFormatter.parse(text);
            } catch (IllegalArgumentException e) {
                // Bad amount: show why and ask again instead of crashing.
                ConsoleMessages.printError(e.getMessage());
            }
        }
    }

    /**
     * Waits for the user to press Enter.
     * Any text typed before pressing Enter is ignored.
     *
     * @throws IllegalStateException if the input stream is closed (for example Ctrl+D)
     */
    public void waitForEnter() {
        readLine(ConsoleMessages.hint(CONTINUE_PROMPT));
    }
}
