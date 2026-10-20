package com.billsplitter.model;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link CustomSplit}: typed-in shares are checked and kept safe from outside changes.
 */
class CustomSplitTest {

    private final Member alice = new Member("Alice");
    private final Member bob = new Member("Bob");
    private final List<Member> members = List.of(alice, bob);

    @Test
    void returnsTheGivenShares() {
        CustomSplit split = new CustomSplit(Map.of(alice, 700L, bob, 300L));

        Map<Member, Long> shares = split.split(1000, members, alice);

        assertEquals(700, shares.get(alice));
        assertEquals(300, shares.get(bob));
    }

    @Test
    void rejectsSharesThatDoNotAddUpToTotal() {
        CustomSplit split = new CustomSplit(Map.of(alice, 500L, bob, 400L));

        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class, () -> split.split(1000, members, alice));
    }

    @Test
    void laterChangesToCallersMapDoNotAffectSplit() {
        Map<Member, Long> input = new LinkedHashMap<>();
        input.put(alice, 500L);
        input.put(bob, 500L);
        CustomSplit split = new CustomSplit(input);

        input.put(bob, 9999L); // the caller changes their map afterwards

        // The defensive copy in the constructor kept the original shares.
        assertEquals(500, split.split(1000, members, alice).get(bob));
    }
}
