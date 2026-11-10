package com.billsplitter.ui;

import com.billsplitter.model.Group;
import com.billsplitter.service.ExpenseService;
import com.billsplitter.service.GroupService;
import com.billsplitter.service.SettlementService;

import java.util.ArrayList;
import java.util.List;

/**
 * The home screen: create a group, open a group, or quit.
 */
public class MainMenu {

    /** Reads and validates everything the user types. */
    private final ConsoleInput input;

    /** Creates and stores the groups. */
    private final GroupService groupService;

    /** Passed on to each group menu, for adding expenses. */
    private final ExpenseService expenseService;

    /** Passed on to each group menu, for settling up. */
    private final SettlementService settlementService;


    /**
     * Creates the main menu.
     *
     * @param input          the console input shared by all menus
     * @param groupService   the service that holds all groups
     * @param expenseService    the service that adds expenses
     * @param settlementService the service that suggests settlement payments
     */
    public MainMenu(ConsoleInput input, GroupService groupService, ExpenseService expenseService,
                    SettlementService settlementService) {
        this.input = input;
        this.groupService = groupService;
        this.expenseService = expenseService;
        this.settlementService = settlementService;
    }

    /**
     * Shows the home screen and handles choices until the user picks {@code 0} (Quit).
     */
    public void run() {
        boolean running = true;
        while (running) {
            printOptions();
            String choice = input.readLine("Enter your choice: ");
            // Arrow-style switch (Java 14+): no "break" needed, and no fall-through bugs.
            switch (choice) {
                case "1" -> createGroup();
                case "2" -> openGroup();
                case "0" -> running = false;
                default -> ConsoleMessages.printError("Invalid choice \"" + choice + "\". Please enter 1, 2 or 0.");
            }
        }
        ConsoleMessages.printInfo("Goodbye!");
    }

    /**
     * Prints the home screen: header, tagline and the list of actions.
     */
    private void printOptions() {
        Screen.printHeaderWithLabel("Home");
        ConsoleMessages.printInfo("Share the fun!");
        Screen.printSection("Actions");
        ConsoleMessages.printOption(1, "Create a group");
        ConsoleMessages.printOption(2, "Open a group");
        ConsoleMessages.printOption(0, "Quit");
        ConsoleMessages.printInfo();
    }

    /**
     * Asks for a group name and its members, then creates the group.
     */
    private void createGroup() {
        // Check the limit first, so the user doesn't type everything for nothing.
        if (groupService.isFull()) {
            ConsoleMessages.printWarning("You already have " + GroupService.MAX_GROUPS + " groups, the maximum.");
            return;
        }
        // Ask for the name and members.
        String groupName = readNewGroupName();

        // Ask for the number of members, then their names.
        int count = input.readInt(
                "How many members (" + Group.MIN_MEMBERS + "-" + Group.MAX_MEMBERS + ")? ",
                Group.MIN_MEMBERS, Group.MAX_MEMBERS);
        List<String> memberNames = readMemberNames(count);

        // The UI already checked everything, but the service has the final say.
        // One block handles both exception types the same way.
        try {
            Group group = groupService.createGroup(groupName, memberNames);
            ConsoleMessages.printSuccess("Group \"" + group.getName() + "\" created with "
                    + group.getMembers().size() + " members: " + JoinText.joinNames(group.getMembers()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            ConsoleMessages.printError("Could not create group: " + e.getMessage());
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
            ConsoleMessages.printError("A group named \"" + name + "\" already exists.");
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
                ConsoleMessages.printError("\"" + name + "\" is already in this group.");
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
     * Lists the groups, lets the user pick one, and opens its group menu.
     */
    private void openGroup() {
        // Get the groups from the service, not from the menu: the service is the source of truth.
        List<Group> groups = groupService.getGroups();
        if (groups.isEmpty()) {
            ConsoleMessages.printWarning("No groups yet. Create one first (option 1).");
            return;
        }
        // Print the groups and ask the user to pick one. 0 means "Back" to the main menu.
        printGroups(groups);
        int choice = input.readInt("Choose a group: ", 0, groups.size());   // 0 = Back, groups.size() = the groups
        if (choice == 0) {
            return; // Back to the main menu
        }
        // The menu numbers groups from 1, but the list index starts at 0.
        Group group = groups.get(choice - 1);

        // Created here so each group menu has its own instance, but they all share the same input and services.
        new GroupMenu(input, group, expenseService, settlementService).run();   //Construct and run the group menu for the chosen group
    }

    /**
     * Prints the groups numbered from 1, plus a "0. Back" option.
     *
     * @param groups the groups to list
     */
    private void printGroups(List<Group> groups) {
        Screen.printHeader("Groups");
        Screen.printSection("Your groups");
        for (int i = 0; i < groups.size(); i++) {
            Group group = groups.get(i);
            ConsoleMessages.printOption(i + 1, group.getName()
                    + " (" + group.getMembers().size() + " members)");
        }
        ConsoleMessages.printOption(0, "Back to home");
        ConsoleMessages.printInfo();
    }
}
