package com.billsplitter.service;

import com.billsplitter.model.Group;
import com.billsplitter.model.Member;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Creates and stores groups, and enforces the group-level rules
 * (at most {@link #MAX_GROUPS} groups, unique group names).
 */
public class GroupService {

    /** Most groups the app can hold. */
    public static final int MAX_GROUPS = 5;

    /** All groups, in the order they were created. Kept in memory only. */
    private final List<Group> groups = new ArrayList<>();   // In-memory storage only; no database yet.

    /**
     * Checks whether the group limit has been reached.
     *
     * @return {@code true} if no more groups can be created
     */
    public boolean isFull() {
        return groups.size() >= MAX_GROUPS;
    }

    /**
     * Checks whether a group with this name already exists, ignoring case.
     *
     * @param name the name to look for
     * @return {@code true} if the name is taken
     */
    public boolean groupNameExists(String name) {
        // Lambda: true as soon as one group has this name
        return groups.stream().anyMatch(g -> g.hasName(name));
        /* Classic equivalent:
        for (Group g : groups) {
            if (g.hasName(name)) {
                return true;
            }
        }
        return false;
        */
    }

    /**
     * Creates a group and stores it.
     *
     * @param name        the group name
     * @param memberNames the member names (2–10, unique ignoring case)
     * @return the new group
     * @throws IllegalStateException    if {@link #MAX_GROUPS} groups already exist
     * @throws IllegalArgumentException if the name is taken or the members are invalid
     */
    public Group createGroup(String name, List<String> memberNames) {
        if (isFull()) {
            throw new IllegalStateException("You can have at most " + MAX_GROUPS + " groups.");
        }
        if (groupNameExists(name)) {
            throw new IllegalArgumentException("A group named \"" + name.trim() + "\" already exists.");
        }
        List<Member> members = new ArrayList<>();
        for (String memberName : memberNames) {
            members.add(new Member(memberName));
        }

        // Group's constructor checks the member count and duplicate names and throws if invalid. If it returns, the group is valid.
        Group group = new Group(name, members);
        groups.add(group);      // Store it in memory only; no database yet.
        return group;
    }

    /**
     * Returns all groups.
     *
     * @return a read-only view of the groups, in creation order
     */
    public List<Group> getGroups() {
        // Return an unmodifiable view of the list, so callers cannot add or remove groups.
        return Collections.unmodifiableList(groups);
    }
}
