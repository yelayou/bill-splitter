package com.billsplitter.ui;

/**
 * Top-level console menu: create a group, open a group, or exit.
 */
public class MainMenu {

    /** Reads and validates everything the user types. */
    private final ConsoleInput input;

    /**
     * Creates the main menu.
     *
     * @param input the console input shared by all menus
     */
    public MainMenu(ConsoleInput input) {
        this.input = input;
    }

    /**
     * Shows the menu and handles choices until the user picks {@code 0} (Exit).
     */
    public void run() {
        boolean running = true;
        while (running) {
            printOptions();
            String choice = input.readLine("Choose an option: ");
            // Arrow-style switch (Java 14+): no "break" needed, and no fall-through bugs.
            switch (choice) {
                case "1" -> createGroup();
                case "2" -> openGroup();
                case "0" -> running = false;
                default -> System.out.println("Invalid option \"" + choice + "\". Please enter 1, 2 or 0.");
            }
        }
        System.out.println("Goodbye!");
    }

    /**
     * Prints the list of options.
     */
    private void printOptions() {
        System.out.println();
        System.out.println("--- Main Menu ---");
        System.out.println("1. Create group");
        System.out.println("2. Open group");
        System.out.println("0. Exit");
    }

    /**
     * Creates a new group (feature 2, not built yet).
     */
    private void createGroup() {
        System.out.println("Create group: coming soon.");
    }

    /**
     * Opens an existing group (built after Create group).
     */
    private void openGroup() {
        System.out.println("Open group: coming soon.");
    }
}
