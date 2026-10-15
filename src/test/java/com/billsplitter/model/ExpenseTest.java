package com.billsplitter.model;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link Expense}: the constructor rejects invalid expenses.
 */
class ExpenseTest {

    private final Member alice = new Member("Alice");
    private final Member bob = new Member("Bob");

    @Test
    void rejectsSharesThatDoNotAddUpToTotal() {
        Map<Member, Long> shares = Map.of(alice, 500L, bob, 400L);

        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class,
                () -> new Expense("Lunch", 1000, alice, SplitType.EQUAL_ALL, shares));
    }

    @Test
    void rejectsZeroAmount() {
        Map<Member, Long> shares = Map.of(alice, 0L, bob, 0L);

        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class,
                () -> new Expense("Lunch", 0, alice, SplitType.EQUAL_ALL, shares));
    }

    @Test
    void rejectsBlankDescription() {
        Map<Member, Long> shares = Map.of(alice, 500L, bob, 500L);

        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class,
                () -> new Expense("  ", 1000, alice, SplitType.EQUAL_ALL, shares));
    }
}
