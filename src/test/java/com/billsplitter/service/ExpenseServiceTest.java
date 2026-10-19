package com.billsplitter.service;

import com.billsplitter.model.Expense;
import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.model.SplitType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link ExpenseService}: equal splits and balance calculation.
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
    void splitEquallyDividesEvenAmountExactly() {
        Map<Member, Long> shares = service.splitEqually(9000, group.getMembers(), alice);

        assertEquals(3000, shares.get(alice));
        assertEquals(3000, shares.get(bob));
        assertEquals(3000, shares.get(carol));
    }

    @Test
    void splitEquallyGivesLeftoverCentsToPayer() {
        // $10.00 / 3 = 333 cents each, 1 cent left over -> payer (Bob) gets 334.
        Map<Member, Long> shares = service.splitEqually(1000, group.getMembers(), bob);

        assertEquals(333, shares.get(alice));
        assertEquals(334, shares.get(bob));
        assertEquals(333, shares.get(carol));
    }

    @Test
    void addEqualExpenseStoresExpenseWithEqualSplitType() {
        Expense expense = service.addEqualExpense(group, "Dinner", 9000, alice);

        assertEquals(1, group.getExpenses().size());
        assertEquals(SplitType.EQUAL_ALL, expense.getSplitType());
        assertEquals(alice, expense.getPayer());
    }

    @Test
    void addEqualExpenseUpdatesBalances() {
        // Alice pays $90 for three people: she is owed $60, Bob and Carol owe $30 each.
        service.addEqualExpense(group, "Dinner", 9000, alice);

        assertEquals(6000, alice.getBalanceCents());
        assertEquals(-3000, bob.getBalanceCents());
        assertEquals(-3000, carol.getBalanceCents());
    }

    @Test
    void addCustomExpenseStoresSharesAndUpdatesBalances() {
        // Carol pays $50: Alice owes $10, Bob owes $25, Carol's own share is $15.
        Map<Member, Long> shares = new LinkedHashMap<>();
        shares.put(alice, 1000L);
        shares.put(bob, 2500L);
        shares.put(carol, 1500L);

        Expense expense = service.addCustomExpense(group, "Groceries", 5000, carol, shares);

        assertEquals(SplitType.CUSTOM, expense.getSplitType());
        assertEquals(2500, expense.getSharesCents().get(bob));
        assertEquals(-1000, alice.getBalanceCents());
        assertEquals(-2500, bob.getBalanceCents());
        assertEquals(3500, carol.getBalanceCents()); // paid 5000, own share 1500
    }

    @Test
    void addCustomExpenseRejectsWrongTotalAndStoresNothing() {
        Map<Member, Long> shares = new LinkedHashMap<>();
        shares.put(alice, 1000L);
        shares.put(bob, 1000L);
        shares.put(carol, 1000L);

        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        assertThrows(IllegalArgumentException.class,
                () -> service.addCustomExpense(group, "Groceries", 5000, carol, shares));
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

        service.addCustomExpense(group, "Bob's ticket", 2000, alice, shares);

        assertEquals(2000, alice.getBalanceCents());
        assertEquals(-2000, bob.getBalanceCents());
        assertEquals(0, carol.getBalanceCents());
    }

    @Test
    void updateExpenseReplacesItAndRecalculatesBalances() {
        service.addEqualExpense(group, "Dinner", 9000, alice);

        // Edit: same position, now Bob paid $30 instead.
        Expense updated = service.createEqualExpense(group, "Dinner", 3000, bob);
        service.updateExpense(group, 0, updated);

        assertEquals(1, group.getExpenses().size());
        assertEquals(updated, group.getExpenses().get(0));
        assertEquals(-1000, alice.getBalanceCents());
        assertEquals(2000, bob.getBalanceCents());
        assertEquals(-1000, carol.getBalanceCents());
    }

    @Test
    void deleteExpenseRemovesItAndRecalculatesBalances() {
        service.addEqualExpense(group, "Dinner", 9000, alice);
        service.addEqualExpense(group, "Taxi", 3000, bob);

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
        service.addEqualExpense(group, "Dinner", 9000, alice);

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
        service.addEqualExpense(group, "Dinner", 1000, bob);
        service.addEqualExpense(group, "Taxi", 2501, carol);

        long total = alice.getBalanceCents() + bob.getBalanceCents() + carol.getBalanceCents();
        assertEquals(0, total);
    }
}
