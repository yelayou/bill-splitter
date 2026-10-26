package com.billsplitter.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link SelectedSplit}: equal shares among selected members, $0 for everyone else.
 */
class SelectedSplitTest {

    private final Member alice = new Member("Alice");
    private final Member bob = new Member("Bob");
    private final Member carol = new Member("Carol");
    private final List<Member> members = List.of(alice, bob, carol);

    @Test
    void onlySelectedMembersShareTheCost() {
        SelectedSplit split = new SelectedSplit(List.of(alice, carol));

        Map<Member, Long> shares = split.split(1000, members, alice);

        assertEquals(500, shares.get(alice));
        assertEquals(0, shares.get(bob));
        assertEquals(500, shares.get(carol));
    }

    @Test
    void leftoverCentsGoToPayerWhenSelected() {
        // $10.01 / 2 = 500 cents each, 1 cent left over -> payer (Carol) gets 501.
        SelectedSplit split = new SelectedSplit(List.of(alice, carol));

        Map<Member, Long> shares = split.split(1001, members, carol);

        assertEquals(500, shares.get(alice));
        assertEquals(501, shares.get(carol));
    }

    @Test
    void leftoverCentsGoToFirstSelectedWhenPayerIsNotSelected() {
        // Bob pays for Alice and Carol only, so the extra cent goes to Alice (first selected).
        SelectedSplit split = new SelectedSplit(List.of(alice, carol));

        Map<Member, Long> shares = split.split(1001, members, bob);

        assertEquals(501, shares.get(alice));
        assertEquals(0, shares.get(bob));
        assertEquals(500, shares.get(carol));
    }

    @Test
    void laterChangesToCallersListDoNotAffectSplit() {
        List<Member> input = new ArrayList<>(List.of(alice, bob));
        SelectedSplit split = new SelectedSplit(input);

        input.add(carol); // the caller changes their list afterwards

        // The copy made in the constructor still has only Alice and Bob.
        assertEquals(0, split.split(1000, members, alice).get(carol));
    }

    @Test
    void rejectsEmptySelection() {
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class, () -> new SelectedSplit(List.of()));
    }

    @Test
    void rejectsDuplicateMembers() {
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class, () -> new SelectedSplit(List.of(alice, alice)));
    }

    @Test
    void rejectsMemberOutsideGroup() {
        Member stranger = new Member("Dan");
        SelectedSplit split = new SelectedSplit(List.of(alice, stranger));

        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class, () -> split.split(1000, members, alice));
    }
}
