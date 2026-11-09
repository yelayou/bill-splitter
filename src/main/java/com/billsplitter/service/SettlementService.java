package com.billsplitter.service;

import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.model.Settlement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Computes the fewest payments needed to settle all balances in a group.
 * <p>
 * Settling only <em>suggests</em> payments: it works on copies of the balances,
 * so the members' real balances are not changed.
 */
public class SettlementService {

    /**
     * Works out who should pay whom so that every balance ends at $0.
     * <p>
     * Greedy algorithm: repeatedly match the member who owes the most with the member
     * who is owed the most, and have the debtor pay the smaller of the two amounts.
     * Each round brings at least one of them to $0, so there are at most
     * (number of members - 1) payments.
     *
     * @param group the group to settle
     * @return the suggested payments, in the order they were found; empty if everyone is settled
     */
    public List<Settlement> settle(Group group) {
        // Create working lists of who owes money and who is owed money.
        List<OpenAmount> debtors = new ArrayList<>();
        List<OpenAmount> creditors = new ArrayList<>();

        // Populate the working lists with members who have non-zero balances.
        for (Member m : group.getMembers()) {
            long balance = m.getBalanceCents();
            if (balance < 0) {
                // Store debts as positive numbers, so both lists can be compared the same way in largest().
                debtors.add(new OpenAmount(m, -balance));
            } else if (balance > 0) {
                creditors.add(new OpenAmount(m, balance));
            }
        }

        List<Settlement> settlements = new ArrayList<>();
        // Balances always add up to $0, so both lists run out at the same time.
        while (!debtors.isEmpty() && !creditors.isEmpty()) {
            // Find the largest debtor and the largest creditor.
            OpenAmount debtor = largest(debtors);
            OpenAmount creditor = largest(creditors);

            // Pay the smaller amount: that fully settles at least one of the two.
            // Math.min() is equivalent to the ternary expression (debtor.cents < creditor.cents ? debtor.cents : creditor.cents)
            long payment = Math.min(debtor.cents, creditor.cents);

            // Add a suggested payment to the settlements list and reduce the amounts.
            settlements.add(new Settlement(debtor.member, creditor.member, payment));
            debtor.cents -= payment;
            creditor.cents -= payment;

            // If the debtor has no more to pay, or creditor has no more to receive, remove them from the list.
            if (debtor.cents == 0) {
                debtors.remove(debtor);
            }if (creditor.cents == 0) {
                creditors.remove(creditor);
            }
        }
        return settlements;
    }

    /**
     * Returns the entry with the largest amount. On a tie, the first one in the list wins,
     * so the result follows the member order and is the same every time.
     *
     * @param amounts the entries to search; not empty
     * @return the entry with the largest amount
     */
    private OpenAmount largest(List<OpenAmount> amounts) {
        // Lambda: compare entries by their cents
        return Collections.max(amounts, Comparator.comparingLong(a -> a.cents));

        //Classic way: loop through the list and keep track of the largest one found so far.
        // OpenAmount largest = amounts.getFirst();
        // for (OpenAmount a : amounts) {
        //     if (a.cents > largest.cents) {
        //         largest = a;
        //     }
        // }
        // return largest;
    }

    /**
     * Working copy of how much a member still owes or is owed while settling.
     * A private class rather than a record: member is final, but cents is not,
     * because it goes down after each payment. Record fields are always final.
     */
    private static class OpenAmount {

        /** The member this amount belongs to. */
        private final Member member;

        /** Amount still open, in cents; always positive while in a list. */
        private long cents;

        /**
         * Creates a working amount.
         *
         * @param member the member
         * @param cents  the open amount in cents
         */
        OpenAmount(Member member, long cents) {
            this.member = member;
            this.cents = cents;
        }
    }
}
