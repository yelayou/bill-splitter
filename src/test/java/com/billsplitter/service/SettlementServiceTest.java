package com.billsplitter.service;

import com.billsplitter.model.EqualSplit;
import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.model.Settlement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link SettlementService}: the greedy "largest debtor pays largest creditor" algorithm.
 */
class SettlementServiceTest {

    private SettlementService service;
    private Member alice;
    private Member bob;
    private Member carol;
    private Member dan;
    private Group group;

    /** Runs before every test, so each test starts from a fresh group with $0 balances. */
    @BeforeEach
    void setUp() {
        service = new SettlementService();
        alice = new Member("Alice");
        bob = new Member("Bob");
        carol = new Member("Carol");
        dan = new Member("Dan");
        group = new Group("Trip", List.of(alice, bob, carol, dan));
    }

    @Test
    void twoPeopleNeedOnePayment() {
        // Alice is owed $10, Bob owes $10, Carol is settled.
        alice.adjustBalance(1000);
        bob.adjustBalance(-1000);
        carol.adjustBalance(0);

        // The greedy algorithm should have Bob pay Alice $10, and Carol does not need to pay or receive anything.
        List<Settlement> settlements = service.settle(group);

        // Records compare by value, so whole lists can be checked with one assertEquals.
        assertEquals(List.of(new Settlement(bob, alice, 1000)), settlements);
    }

    @Test
    void largestDebtorPaysLargestCreditorFirst() {
        // Alice is owed $67.50, Bob owes $47.50, Carol is owed $2.50, Dan owes $22.50.
        alice.adjustBalance(6750);
        bob.adjustBalance(-4750);
        carol.adjustBalance(250);
        dan.adjustBalance(-2250);

        // The greedy algorithm should have Bob pay Alice $47.50, then Dan pay Alice $20.00 and Carol $2.50.
        List<Settlement> settlements = service.settle(group);

        // Records compare by value, so whole lists can be checked with one assertEquals.
        assertEquals(List.of(
                new Settlement(bob, alice, 4750),
                new Settlement(dan, alice, 2000),
                new Settlement(dan, carol, 250)), settlements);
    }

    @Test
    void everyoneSettledNeedsNoPayments() {
        assertTrue(service.settle(group).isEmpty());
    }

    @Test
    void paymentsBringEveryBalanceToZero() {
        // Realistic balances from several expenses.
        ExpenseService expenseService = new ExpenseService();
        expenseService.addExpense(group, "Cabin", 100001, alice, new EqualSplit());
        expenseService.addExpense(group, "Ski passes", 34567, bob, new EqualSplit());
        expenseService.addExpense(group, "Groceries", 9999, carol, new EqualSplit());

        List<Settlement> settlements = service.settle(group);

        // Apply every payment to a copy of the balances: all must end at exactly 0.
        Map<Member, Long> balances = new HashMap<>();
        for (Member m : group.getMembers()) {
            balances.put(m, m.getBalanceCents());
        }
        for (Settlement s : settlements) {
            balances.put(s.from(), balances.get(s.from()) + s.amountCents());
            balances.put(s.to(), balances.get(s.to()) - s.amountCents());
        }
        for (long balance : balances.values()) {
            assertEquals(0, balance);
        }
        // Each payment settles at least one person, so never more than members - 1 payments.
        assertTrue(settlements.size() <= group.getMembers().size() - 1);
    }

    @Test
    void settleDoesNotChangeRealBalances() {
        alice.adjustBalance(1000);
        bob.adjustBalance(-1000);

        service.settle(group);

        assertEquals(1000, alice.getBalanceCents());
        assertEquals(-1000, bob.getBalanceCents());
    }
}
