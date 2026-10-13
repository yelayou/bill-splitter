package com.billsplitter.ui;

import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.service.GroupService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Top-level console menu: create a group, open a group, or exit.
 */
public class MainMenu {

    /** Reads and validates everything the user types. */
    private final ConsoleInput input;

    /** Creates and stores the groups. */
    private final GroupService groupService;

    /**
     * Creates the main menu.
     *
     * @param input        the console input shared by all menus
     * @param groupService the service that holds all groups
     */
    public MainMenu(ConsoleInput input, GroupService groupService) {
        this.input = input;
        this.groupService = groupService;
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
     * Asks for a group name and its members, then creates the group.
     */
    private void createGroup() {
        // Check the limit first, so the user doesn't type everything for nothing.
        if (groupService.isFull()) {
            System.out.println("You already have " + GroupService.MAX_GROUPS + " groups, the maximum.");
            return;
        }
        String groupName = readNewGroupName();
        int count = input.readInt(
                "How many members (" + Group.MIN_MEMBERS + "-" + Group.MAX_MEMBERS + ")? ",
                Group.MIN_MEMBERS, Group.MAX_MEMBERS);
        List<String> memberNames = readMemberNames(count);

        // The UI already checked everything, but the service has the final say.
        // One block handles both exception types the same way.
        try {
            Group group = groupService.createGroup(groupName, memberNames);
            System.out.println("Group \"" + group.getName() + "\" created with "
                    + group.getMembers().size() + " members: " + joinNames(group.getMembers()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Could not create group: " + e.getMessage());
        }
    }

    /**
     * Asks for a group name until the user types one that is not blank and not taken.
     *
     * @return the new group name
     */
    private String readNewGroupName() {
        while (true) {
            String name = input.readNonBlank("Group name: ");
            if (!groupService.groupNameExists(name)) {
                return name;
            }
            System.out.println("A group named \"" + name + "\" already exists.");
        }
    }

    /**
     * Asks for {@code count} member names, rejecting blanks and duplicates (ignoring case).
     *
     * @param count how many names to read
     * @return the names, in the order typed
     */
    private List<String> readMemberNames(int count) {
        List<String> names = new ArrayList<>();
        while (names.size() < count) {
            String name = input.readNonBlank("Member " + (names.size() + 1) + ": ");
            if (containsIgnoreCase(names, name)) {
                System.out.println("\"" + name + "\" is already in this group.");
            } else {
                names.add(name);
            }
        }
        return names;
    }

    /**
     * Checks whether a list already holds a name, ignoring case.
     *
     * @param names the names entered so far
     * @param name  the new name
     * @return {@code true} if the name is already in the list
     */
    private boolean containsIgnoreCase(List<String> names, String name) {
        for (String existing : names) {
            if (existing.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Joins member names with commas, for example "Alice, Bob, Carol".
     *
     * @param members the members to list
     * @return the names separated by ", "
     */
    private String joinNames(List<Member> members) {
        // Method reference: turn each Member into its name, then join with ", "
        return members.stream()
                .map(Member::getName)
                .collect(Collectors.joining(", "));
        /* Classic way: build a StringBuilder and append each name with a comma in between.
        StringBuilder result = new StringBuilder();
        for (Member m : members) {
            if (result.length() > 0) {
                result.append(", ");
            }
            result.append(m.getName());
        }
        return result.toString();
        */
    }

    /**
     * Opens an existing group (built after Create group).
     */
    private void openGroup() {
        System.out.println("Open group: coming soon.");
    }
}
