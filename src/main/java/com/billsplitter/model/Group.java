package com.billsplitter.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A named group of members and the expenses they share.
 * <p>
 * The constructor checks every rule, so an invalid group can never exist.
 */
public class Group {

    /** Fewest members a group may have. */
    public static final int MIN_MEMBERS = 2;

    /** Most members a group may have. */
    public static final int MAX_MEMBERS = 10;

    /** Group name; fixed once the group is created. */
    private final String name;

    /** Members in the order they were entered. */
    private final List<Member> members;

    /** Expenses in the order they were added. */
    private final List<Expense> expenses = new ArrayList<>();

    /**
     * Creates a group.
     *
     * @param name    the group name; surrounding spaces are trimmed
     * @param members the members (2–10, names unique ignoring case)
     * @throws IllegalArgumentException if the name is blank, the member count is out of range,
     *                                  or two members share a name
     */
    public Group(String name, List<Member> members) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Group name cannot be empty.");
        }
        if (members == null || members.size() < MIN_MEMBERS || members.size() > MAX_MEMBERS) {
            throw new IllegalArgumentException(
                    "A group needs " + MIN_MEMBERS + " to " + MAX_MEMBERS + " members.");
        }
        checkUniqueNames(members);
        this.name = name.trim();
        // Defensive copy: later changes to the caller's list cannot change this group.
        this.members = new ArrayList<>(members);
    }

    /**
     * Returns the group name.
     *
     * @return the trimmed name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the members of the group.
     *
     * @return a read-only view of the members; calling {@code add} or {@code remove} on it throws
     */
    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    /**
     * Returns the expenses of the group.
     *
     * @return a read-only view of the expenses, in the order they were added
     */
    public List<Expense> getExpenses() {
        return Collections.unmodifiableList(expenses);
    }

    /**
     * Adds an expense to the group.
     *
     * @param expense the expense to add
     * @throws IllegalArgumentException if the payer or anyone with a share is not in this group
     */
    public void addExpense(Expense expense) {
        // contains() uses equals(); Member doesn't override it, so this checks
        // for the exact same Member object, which is what we want here.
        if (!members.contains(expense.getPayer())) {
            throw new IllegalArgumentException("The payer is not in this group.");
        }
        for (Member m : expense.getSharesCents().keySet()) {
            if (!members.contains(m)) {
                throw new IllegalArgumentException(m.getName() + " is not in this group.");
            }
        }
        expenses.add(expense);
    }

    /**
     * Checks whether this group has the given name, ignoring case and surrounding spaces.
     *
     * @param otherName the name to compare
     * @return {@code true} if the names match
     */
    public boolean hasName(String otherName) {
        return otherName != null && name.equalsIgnoreCase(otherName.trim());
    }

    /**
     * Throws if two members share a name (ignoring case).
     *
     * @param members the members to check
     */
    private static void checkUniqueNames(List<Member> members) {
        // Compare each member with every member after it (i < j), so each pair is checked once.
        for (int i = 0; i < members.size(); i++) {
            for (int j = i + 1; j < members.size(); j++) {
                if (members.get(i).hasName(members.get(j).getName())) {
                    throw new IllegalArgumentException(
                            "Duplicate member name: \"" + members.get(j).getName() + "\".");
                }
            }
        }
    }
}
