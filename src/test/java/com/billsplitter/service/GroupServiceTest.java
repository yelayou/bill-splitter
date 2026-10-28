package com.billsplitter.service;

import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link GroupService}: creating and storing groups, unique names, and the group limit.
 */
class GroupServiceTest {

    // The service under test: it holds all groups and creates new ones.
    private GroupService groupService;

    /** Runs before every test, so each test starts from a fresh service with no groups. */
    @BeforeEach
    void setUp() {
        groupService = new GroupService();
    }

    /** Creates the maximum number of groups with unique names and valid members. */
    private void createMaxGroups() {
        for (int i = 1; i <= GroupService.MAX_GROUPS; i++) {
            groupService.createGroup("Group " + i, List.of("Alice", "Bob"));
        }
    }

    /** Creates a list of member names that exceeds the maximum allowed. */
    private List<String> tooManyMembersNames(){
        List<String> names = new ArrayList<>();
        for (int i = 1; i <= Group.MAX_MEMBERS + 1; i++) { // +1 to exceed the limit
            names.add("Member " + i);
        }
        return names;
    }

    @Test
    void newServiceHasNoGroupsAndIsNotFull() {
        assertTrue(groupService.getGroups().isEmpty());
        assertFalse(groupService.isFull());
    }

    @Test
    void createGroupStoresAndReturnsTheGroup() {
        Group createdGroup = groupService.createGroup("Ski Trip", List.of("Alice", "Bob"));

        assertEquals(1, groupService.getGroups().size());
        assertSame(createdGroup, groupService.getGroups().getFirst());
        assertEquals("Ski Trip", createdGroup.getName());
        assertEquals(List.of("Alice", "Bob"),
                createdGroup.getMembers().stream().map(Member::getName).toList());

        /* Classic equivalent of the last line:
         List<String> memberNames = new ArrayList<>();
         for (Member m : createdGroup.getMembers()) {
            memberNames.add(m.getName());
         }
         assertEquals(List.of("Alice", "Bob"), memberNames);
         */
    }

    @Test
    void groupNameExistsIgnoresCase() {
        groupService.createGroup("Ski Trip", List.of("Alice", "Bob"));

        assertTrue(groupService.groupNameExists("ski trip"));
        assertTrue(groupService.groupNameExists("SKI TRIP"));
        assertFalse(groupService.groupNameExists("Beach Trip"));
    }

    @Test
    void rejectsDuplicateNamesIgnoringCase() {
        groupService.createGroup("Ski Trip", List.of("Alice", "Bob"));

        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> groupService.createGroup("ski trip", List.of("Carol", "Dan")));
        assertEquals(1, groupService.getGroups().size()); // The second group was not created
        assertTrue(e.getMessage().contains("already exists"));
    }

    @Test
    void isFullReturnsTrueWhenMaxGroupsReached() {
        createMaxGroups();
        assertTrue(groupService.isFull());
    }

    @Test
    void createGroupThrowsWhenMaxGroupsReached() {
        createMaxGroups();
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalStateException.class,
                () -> groupService.createGroup("Extra Group", List.of("Carol", "Dan")));
    }

    @Test
    void rejectsTooFewMembers() {
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class,
                () -> groupService.createGroup("Ski Trip", List.of("Alice"))); // Too few members
        assertTrue(groupService.getGroups().isEmpty());
    }

    @Test
    void rejectsTooManyMembers() {
        List<String> names = tooManyMembersNames();

        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class,
                () -> groupService.createGroup("Big Trip", names));
        assertTrue(groupService.getGroups().isEmpty());
    }

    @Test
    void getGroupsIsReturningAReadOnlyList() {
        groupService.createGroup("Ski Trip", List.of("Alice", "Bob"));
        List<Group> groups = groupService.getGroups();
        // Method reference: groups::clear is the code assertThrows runs and expects to fail.
        // Classic equivalent: the lambda () -> groups.clear(), or a try/catch that calls fail()
        // if clear() does not throw.
        assertThrows(UnsupportedOperationException.class, groups::clear);
    }
}
