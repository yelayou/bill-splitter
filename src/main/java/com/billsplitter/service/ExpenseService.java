package com.billsplitter.service;

import com.billsplitter.model.Expense;
import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.model.SplitType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for adding, editing and deleting expenses and recalculating balances.
 */
public class ExpenseService {

    /**
     * Adds an expense split equally among all members of the group,
     * then recalculates every member's balance.
     *
     * @param group       the group the expense belongs to
     * @param description what the money was spent on
     * @param amountCents the total in cents; must be more than 0
     * @param payer       the member who paid
     * @return the new expense
     * @throws IllegalArgumentException if any value is invalid
     */
    public Expense addEqualExpense(Group group, String description, long amountCents, Member payer) {
        Expense expense = createEqualExpense(group, description, amountCents, payer);
        addExpense(group, expense);
        return expense;
    }

    /**
     * Adds an expense with a custom share for each member,
     * then recalculates every member's balance.
     *
     * @param group       the group the expense belongs to
     * @param description what the money was spent on
     * @param amountCents the total in cents; must be more than 0
     * @param payer       the member who paid
     * @param sharesCents each member's share in cents; must add up to {@code amountCents}
     * @return the new expense
     * @throws IllegalArgumentException if any value is invalid or the shares don't add up
     */
    public Expense addCustomExpense(Group group, String description, long amountCents,
                                    Member payer, Map<Member, Long> sharesCents) {
        Expense expense = createCustomExpense(description, amountCents, payer, sharesCents);
        addExpense(group, expense);
        return expense;
    }

    /**
     * Builds (but does not store) an expense split equally among all members of the group.
     *
     * @param group       the group whose members share the cost
     * @param description what the money was spent on
     * @param amountCents the total in cents; must be more than 0
     * @param payer       the member who paid; gets any leftover cents
     * @return the new expense
     * @throws IllegalArgumentException if any value is invalid
     */
    public Expense createEqualExpense(Group group, String description, long amountCents, Member payer) {
        Map<Member, Long> shares = splitEqually(amountCents, group.getMembers(), payer);
        return new Expense(description, amountCents, payer, SplitType.EQUAL_ALL, shares);
    }

    /**
     * Builds (but does not store) an expense with a custom share for each member.
     *
     * @param description what the money was spent on
     * @param amountCents the total in cents; must be more than 0
     * @param payer       the member who paid
     * @param sharesCents each member's share in cents; must add up to {@code amountCents}
     * @return the new expense
     * @throws IllegalArgumentException if any value is invalid or the shares don't add up
     */
    public Expense createCustomExpense(String description, long amountCents,
                                       Member payer, Map<Member, Long> sharesCents) {
        // Expense's constructor checks that the shares add up, before anything is stored.
        return new Expense(description, amountCents, payer, SplitType.CUSTOM, sharesCents);
    }

    /**
     * Stores an expense in the group and recalculates balances.
     *
     * @param group   the group to add to
     * @param expense the expense to add
     * @throws IllegalArgumentException if the payer or anyone with a share is not in the group
     */
    public void addExpense(Group group, Expense expense) {
        group.addExpense(expense);
        recalculateBalances(group);
    }

    /**
     * Replaces the expense at a position with a new one and recalculates balances.
     *
     * @param group   the group the expense belongs to
     * @param index   the position, starting at 0
     * @param expense the new expense
     * @throws IllegalArgumentException if the index is out of range or the expense is invalid
     */
    public void updateExpense(Group group, int index, Expense expense) {
        group.replaceExpense(index, expense);
        recalculateBalances(group);
    }

    /**
     * Removes the expense at a position and recalculates balances.
     *
     * @param group the group the expense belongs to
     * @param index the position, starting at 0
     * @return the removed expense
     * @throws IllegalArgumentException if the index is out of range
     */
    public Expense deleteExpense(Group group, int index) {
        Expense removed = group.removeExpense(index);
        recalculateBalances(group);
        return removed;
    }

    /**
     * Divides an amount equally. Leftover cents (when the amount doesn't divide evenly)
     * go to the payer's share.
     * <p>
     * Example: 1000 cents among 3 members, Alice paying, gives Alice 334, Bob 333, Carol 333.
     *
     * @param amountCents the total in cents
     * @param members     the members sharing the cost
     * @param payer       the member who gets the leftover cents; must be in {@code members}
     * @return each member's share, in member order; the shares add up to {@code amountCents}
     */
    Map<Member, Long> splitEqually(long amountCents, List<Member> members, Member payer) {
        // Integer division drops the remainder: 1000 / 3 = 333, and 1000 % 3 = 1 is left over.
        long baseShare = amountCents / members.size();
        long leftover = amountCents % members.size();

        // LinkedHashMap keeps insertion order, so shares print in the same order as the members.
        Map<Member, Long> shares = new LinkedHashMap<>();
        for (Member m : members) {
            shares.put(m, baseShare);
        }
        // The payer absorbs the leftover cents.
        shares.put(payer, baseShare + leftover);
        return shares;
    }

    /**
     * Recalculates every member's balance from scratch, using all of the group's expenses.
     * <p>
     * For each expense the payer is credited the full amount, and each member is debited
     * their share. A payer who also has a share ends up with: amount - own share.
     *
     * @param group the group to recalculate
     */
    public void recalculateBalances(Group group) {
        for (Member m : group.getMembers()) {
            m.resetBalance();
        }
        for (Expense expense : group.getExpenses()) {
            expense.getPayer().adjustBalance(expense.getAmountCents());
            // entrySet() gives each key-value pair: the member and their share.
            for (Map.Entry<Member, Long> entry : expense.getSharesCents().entrySet()) {
                entry.getKey().adjustBalance(-entry.getValue());
            }
        }
    }
}
