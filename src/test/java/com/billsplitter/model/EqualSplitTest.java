package com.billsplitter.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link EqualSplit}: equal shares, with leftover cents going to the payer.
 */
class EqualSplitTest {

    private final Member alice = new Member("Alice");
    private final Member bob = new Member("Bob");
    private final Member carol = new Member("Carol");
    private final List<Member> members = List.of(alice, bob, carol);
    private final EqualSplit split = new EqualSplit();

    @Test
    void dividesEvenAmountExactly() {
        Map<Member, Long> shares = split.split(9000, members, alice);

        assertEquals(3000, shares.get(alice));
        assertEquals(3000, shares.get(bob));
        assertEquals(3000, shares.get(carol));
    }

    @Test
    void givesLeftoverCentsToPayer() {
        // $10.00 / 3 = 333 cents each, 1 cent left over -> payer (Bob) gets 334.
        Map<Member, Long> shares = split.split(1000, members, bob);

        assertEquals(333, shares.get(alice));
        assertEquals(334, shares.get(bob));
        assertEquals(333, shares.get(carol));
    }
}
