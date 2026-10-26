package com.billsplitter.service;

import com.billsplitter.model.CustomSplit;
import com.billsplitter.model.EqualSplit;
import com.billsplitter.model.Expense;
import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.model.SelectedSplit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link ExpenseService}: adding, editing and deleting expenses, and balance calculation.
 */
class ExpenseServiceTest {

    private ExpenseService service;
    private Member alice;
    private Member bob;
    private Member carol;
    private Group group;

    /** Runs before every test, so each test starts from a fresh group. */
    @BeforeEach
    void setUp() {
        service = new ExpenseService();
        alice = new Member("Alice");
        bob = new Member("Bob");
        carol = new Member("Carol");
        group = new Group("Ski Trip", List.of(alice, bob, carol));
    }

    @Test
    void addExpenseKeepsTheChosenStrategy() {
        Expense expense = service.addExpense(group, "Dinner", 9000, alice, new EqualSplit());

        assertEquals(1, group.getExpenses().size());
        assertInstanceOf(EqualSplit.class, expense.getSplitStrategy());
        assertEquals(alice, expense.getPayer());
    }

    @Test
    void equalExpenseUpdatesBalances() {
        // Alice pays $90 for three people: she is owed $60, Bob and Carol owe $30 each.
        service.addExpense(group, "Dinner", 9000, alice, new EqualSplit());

        assertEquals(6000, alice.getBalanceCents());
        assertEquals(-3000, bob.getBalanceCents());
        assertEquals(-3000, carol.getBalanceCents());
    }

    @Test
    void customExpenseStoresSharesAndUpdatesBalances() {
        // Carol pays $50: Alice owes $10, Bob owes $25, Carol's own share is $15.
        Map<Member, Long> shares = new LinkedHashMap<>();
        shares.put(alice, 1000L);
        shares.put(bob, 2500L);
        shares.put(carol, 1500L);

        Expense expense = service.addExpense(group, "Groceries", 5000, carol, new CustomSplit(shares));

        assertInstanceOf(CustomSplit.class, expense.getSplitStrategy());
        assertEquals(2500, expense.getSharesCents().get(bob));
        assertEquals(-1000, alice.getBalanceCents());
        assertEquals(-2500, bob.getBalanceCents());
        assertEquals(3500, carol.getBalanceCents()); // paid 5000, own share 1500
    }

    @Test
    void customExpenseRejectsWrongTotalAndStoresNothing() {
        Map<Member, Long> shares = new LinkedHashMap<>();
        shares.put(alice, 1000L);
        shares.put(bob, 1000L);
        shares.put(carol, 1000L);

        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class,
                () -> service.addExpense(group, "Groceries", 5000, carol, new CustomSplit(shares)));
        assertTrue(group.getExpenses().isEmpty());
        assertEquals(0, carol.getBalanceCents());
    }

    @Test
    void customShareOfZeroIsAllowed() {
        // Alice pays $20 for Bob only: Alice's and Carol's shares are $0.
        Map<Member, Long> shares = new LinkedHashMap<>();
        shares.put(alice, 0L);
        shares.put(bob, 2000L);
        shares.put(carol, 0L);

        service.addExpense(group, "Bob's ticket", 2000, alice, new CustomSplit(shares));

        assertEquals(2000, alice.getBalanceCents());
        assertEquals(-2000, bob.getBalanceCents());
        assertEquals(0, carol.getBalanceCents());
    }

    @Test
    void selectedExpenseOnlyChargesSelectedMembers() {
        // Alice pays $30 for Bob and Carol only: she is owed $30, they owe $15 each.
        service.addExpense(group, "Concert tickets", 3000, alice, new SelectedSplit(List.of(bob, carol)));

        assertEquals(3000, alice.getBalanceCents());
        assertEquals(-1500, bob.getBalanceCents());
        assertEquals(-1500, carol.getBalanceCents());
    }

    @Test
    void updateExpenseReplacesItAndRecalculatesBalances() {
        service.addExpense(group, "Dinner", 9000, alice, new EqualSplit());

        // Edit: same position, now Bob paid $30 instead.
        Expense updated = service.createExpense(group, "Dinner", 3000, bob, new EqualSplit());
        service.updateExpense(group, 0, updated);

        assertEquals(1, group.getExpenses().size());
        assertEquals(updated, group.getExpenses().get(0));
        assertEquals(-1000, alice.getBalanceCents());
        assertEquals(2000, bob.getBalanceCents());
        assertEquals(-1000, carol.getBalanceCents());
    }

    @Test
    void deleteExpenseRemovesItAndRecalculatesBalances() {
        service.addExpense(group, "Dinner", 9000, alice, new EqualSplit());
        service.addExpense(group, "Taxi", 3000, bob, new EqualSplit());

        Expense removed = service.deleteExpense(group, 0); // delete "Dinner"

        assertEquals("Dinner", removed.getDescription());
        assertEquals(1, group.getExpenses().size());
        // Only the taxi is left: Bob is owed $20, Alice and Carol owe $10 each.
        assertEquals(-1000, alice.getBalanceCents());
        assertEquals(2000, bob.getBalanceCents());
        assertEquals(-1000, carol.getBalanceCents());
    }

    @Test
    void deletingLastExpenseResetsBalancesToZero() {
        service.addExpense(group, "Dinner", 9000, alice, new EqualSplit());

        service.deleteExpense(group, 0);

        assertTrue(group.getExpenses().isEmpty());
        assertEquals(0, alice.getBalanceCents());
        assertEquals(0, bob.getBalanceCents());
    }

    @Test
    void deleteWithInvalidIndexThrows() {
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class, () -> service.deleteExpense(group, 0));
    }

    @Test
    void balancesAlwaysAddUpToZero() {
        service.addExpense(group, "Dinner", 1000, bob, new EqualSplit());
        service.addExpense(group, "Taxi", 2501, carol, new EqualSplit());

        long total = alice.getBalanceCents() + bob.getBalanceCents() + carol.getBalanceCents();
        assertEquals(0, total);
    }
}
