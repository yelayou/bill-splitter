package com.billsplitter.service;

import com.billsplitter.model.Expense;
import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.model.SplitType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
    void balancesAlwaysAddUpToZero() {
        service.addEqualExpense(group, "Dinner", 1000, bob);
        service.addEqualExpense(group, "Taxi", 2501, carol);

        long total = alice.getBalanceCents() + bob.getBalanceCents() + carol.getBalanceCents();
        assertEquals(0, total);
    }
}
