package com.billsplitter.ui;

import com.billsplitter.model.Group;

/**
 * Console menu for working inside one group: expenses, balances and settle up.
 */
public class GroupMenu {

    /** Reads and validates everything the user types. */
    private final ConsoleInput input;

    /** The group this menu works on. */
    private final Group group;

    /**
     * Creates the menu for one group.
     *
     * @param input the console input shared by all menus
     * @param group the group to work on
     */
    public GroupMenu(ConsoleInput input, Group group) {
        this.input = input;
        this.group = group;
    }

    /**
     * Shows the menu and handles choices until the user picks {@code 0} (Back).
     */
    public void run() {
        boolean running = true;
        while (running) {
            printOptions();
            String choice = input.readLine("Choose an option: ");
            switch (choice) {
                case "1" -> comingSoon("Add expense");
                case "2" -> comingSoon("View expenses");
                case "3" -> comingSoon("Edit or delete expense");
                case "4" -> comingSoon("View balances");
                case "5" -> comingSoon("Settle up");
                case "0" -> running = false;
                default -> System.out.println("Invalid option \"" + choice + "\". Please enter a number from 0 to 5.");
            }
        }
    }

    /**
     * Prints the group header and the list of options.
     */
    private void printOptions() {
        System.out.println();
        System.out.println("--- Group: " + group.getName() + " ---");
        System.out.println("Members: " + MenuText.joinNames(group.getMembers()));
        System.out.println("1. Add expense");
        System.out.println("2. View expenses");
        System.out.println("3. Edit or delete expense");
        System.out.println("4. View balances");
        System.out.println("5. Settle up");
        System.out.println("0. Back to main menu");
    }

    /**
     * Placeholder for features built in later steps.
     *
     * @param feature the feature name to show
     */
    private void comingSoon(String feature) {
        System.out.println(feature + ": coming soon.");
    }
}
