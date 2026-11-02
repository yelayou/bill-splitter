package com.billsplitter.ui;

import com.billsplitter.OutputCapture;
import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.service.ExpenseService;
import com.billsplitter.service.GroupService;
import com.billsplitter.service.SettlementService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link MainMenu}: whole console sessions are scripted as one String
 * ("\n" = Enter), run through the real services, and checked by the groups created
 * and the text printed.
 */
class MainMenuTest {

    /** Captures what the menu prints. */
    private final OutputCapture console = new OutputCapture();

    /** The real service, so tests can check which groups the session created. */
    private GroupService groupService;

    @BeforeEach
    void setUp() {
        groupService = new GroupService();
        console.start();
    }

    @AfterEach
    void tearDown() {
        console.stop();
    }

    /**
     * Runs the home screen with a scripted session, as if the user typed it.
     *
     * @param script every line the user types, each ending with "\n"
     */
    private void runSession(String script) {
        // Constructor injection makes this possible: the menu gets a Scanner over a String, not System.in.
        new MainMenu(new ConsoleInput(new Scanner(script)), groupService,
                new ExpenseService(), new SettlementService()).run();
    }

    @Test
    void createGroupStoresGroupAndQuitSaysGoodbye() {
        // 1 = Create a group, name, 2 members, their names, then 0 = Quit.
        runSession("1\nWeekend trip\n2\nAlex\nSam\n0\n");

        assertEquals(1, groupService.getGroups().size());
        Group group = groupService.getGroups().getFirst();
        assertEquals("Weekend trip", group.getName());
        assertEquals(List.of("Alex", "Sam"), group.getMembers().stream().map(Member::getName).toList());
        /* Classic equivalent of the line above: a for-each loop that adds each member's name
           to a new ArrayList, then assertEquals on that list. */
        assertTrue(console.text().contains("✔ Group \"Weekend trip\" created with 2 members: Alex, Sam"));
        assertTrue(console.text().contains("Goodbye!"));
    }

    @Test
    void createGroupRejectsTakenGroupNameAndDuplicateMember() {
        groupService.createGroup("Trip", List.of("Kim", "Lee"));

        // "trip" is taken (any case), so the name is asked again; "alex" repeats "Alex", so member 2 is asked again.
        runSession("1\ntrip\nBeach\n3\nAlex\nalex\nSam\nKim\n0\n");

        assertTrue(console.text().contains("✖ A group named \"trip\" already exists."));
        assertTrue(console.text().contains("✖ \"alex\" is already in this group."));
        Group beach = groupService.getGroups().get(1);
        assertEquals(List.of("Alex", "Sam", "Kim"), beach.getMembers().stream().map(Member::getName).toList());
    }

    @Test
    void createGroupWhenFullWarnsWithoutAskingForDetails() {
        for (int i = 1; i <= GroupService.MAX_GROUPS; i++) {
            groupService.createGroup("Group " + i, List.of("Alex", "Sam"));
        }

        runSession("1\n0\n");

        assertTrue(console.text().contains("⚠ You already have " + GroupService.MAX_GROUPS + " groups, the maximum."));
        assertEquals(GroupService.MAX_GROUPS, groupService.getGroups().size());
    }

    @Test
    void openGroupWithNoGroupsWarns() {
        runSession("2\n0\n");

        assertTrue(console.text().contains("⚠ No groups yet. Create one first (option 1)."));
    }

    @Test
    void openGroupListsGroupsAndZeroGoesBackHome() {
        groupService.createGroup("Weekend trip", List.of("Alex", "Sam"));

        // 2 = Open a group, 0 = Back to home, 0 = Quit.
        runSession("2\n0\n0\n");

        String printed = console.text();
        assertTrue(printed.contains("DUTCHI / GROUPS"));
        assertTrue(printed.contains("1. Weekend trip (2 members)"));
        assertFalse(printed.contains("DUTCHI / WEEKEND TRIP")); // The group screen never opened.
    }

    @Test
    void openGroupShowsTheGroupScreen() {
        groupService.createGroup("Weekend trip", List.of("Alex", "Sam"));

        // 2 = Open a group, 1 = the first group, 0 = Back to home, 0 = Quit.
        runSession("2\n1\n0\n0\n");

        String printed = console.text();
        assertTrue(printed.contains("DUTCHI / WEEKEND TRIP"));
        assertTrue(printed.contains("Alex · Sam"));
    }

    @Test
    void invalidChoiceShowsErrorAndRepeatsMenu() {
        runSession("9\n0\n");

        assertTrue(console.text().contains("✖ Invalid choice \"9\". Please enter 1, 2 or 0."));
        assertTrue(console.text().contains("Goodbye!"));
    }

    @Test
    void closedInputStopsTheMenu() {
        // No input at all, like pressing Ctrl+D: the menu cannot wait forever, so it throws.
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown.
        assertThrows(IllegalStateException.class, () -> runSession(""));
    }
}
