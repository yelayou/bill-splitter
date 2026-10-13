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
