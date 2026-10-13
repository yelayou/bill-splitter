package com.billsplitter.ui;

import java.util.Scanner;

/**
 * Reads and validates user input from the console so bad input never crashes the app.
 */
public class ConsoleInput {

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
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Input closed.");
        }
        return scanner.nextLine().trim();
    }
}
