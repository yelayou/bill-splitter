package com.billsplitter.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for the {@link Settlement} record: generated accessors, value equality and validation.
 */
class SettlementTest {

    private final Member alice = new Member("Alice");
    private final Member bob = new Member("Bob");

    @Test
    void recordGivesAccessorsAndValueEquality() {
        Settlement s = new Settlement(bob, alice, 500);

        assertEquals(bob, s.from());
        assertEquals(alice, s.to());
        assertEquals(500, s.amountCents());
        // Two records with the same values are equal, even though they are different objects.
        assertEquals(new Settlement(bob, alice, 500), s);
    }

    @Test
    void rejectsZeroAmount() {
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class, () -> new Settlement(bob, alice, 0));
    }

    @Test
    void rejectsPayingYourself() {
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class, () -> new Settlement(alice, alice, 500));
    }
}
