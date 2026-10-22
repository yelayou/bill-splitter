package com.billsplitter.service;

import com.billsplitter.model.Expense;
import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.model.SplitStrategy;

import java.util.Map;

/**
 * Business logic for adding, editing and deleting expenses and recalculating balances.
 */
public class ExpenseService {

    /**
     * Builds an expense with the given split strategy and adds it to the group,
     * then recalculates every member's balance.
     *
     * @param group         the group the expense belongs to
     * @param description   what the money was spent on
     * @param amountCents   the total in cents; must be more than 0
     * @param payer         the member who paid
     * @param splitStrategy how to divide the amount, for example {@code new EqualSplit()}
     * @return the new expense
     * @throws IllegalArgumentException if any value is invalid or the shares don't add up
     */
    public Expense addExpense(Group group, String description, long amountCents,
                              Member payer, SplitStrategy splitStrategy) {
        Expense expense = createExpense(group, description, amountCents, payer, splitStrategy);
        addExpense(group, expense);
        return expense;
    }

    /**
     * Builds (but does not store) an expense, using a split strategy to work out the shares.
     * <p>
     * This method depends only on the {@link SplitStrategy} interface, never on
     * {@code EqualSplit} or {@code CustomSplit}, so a new split type needs no change here.
     *
     * @param group         the group whose members share the cost
     * @param description   what the money was spent on
     * @param amountCents   the total in cents; must be more than 0
     * @param payer         the member who paid
     * @param splitStrategy how to divide the amount
     * @return the new expense
     * @throws IllegalArgumentException if any value is invalid or the shares don't add up
     */
    public Expense createExpense(Group group, String description, long amountCents,
                                 Member payer, SplitStrategy splitStrategy) {
        if (splitStrategy == null) {
            throw new IllegalArgumentException("A split type is required.");
        }

        // Polymorphism: Java calls EqualSplit's or CustomSplit's split(), depending on which object was passed in at runtime.
        Map<Member, Long> shares = splitStrategy.split(amountCents, group.getMembers(), payer);

        // Expense's constructor checks the shares again, before anything is stored.
        return new Expense(description, amountCents, payer, splitStrategy, shares);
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
        recalculateBalances(group); // Recalculate balances after adding the expense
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
        /*
         * For each expense, the payer is credited the full amount, and each member is debited their share.
         * A payer who also has a share ends up with: amount - own share.
         */
        for (Expense expense : group.getExpenses()) {
            expense.getPayer().adjustBalance(expense.getAmountCents());

            // entrySet() gives each key-value pair: the member and their share.
            for (Map.Entry<Member, Long> entry : expense.getSharesCents().entrySet()) {
                entry.getKey().adjustBalance(-entry.getValue());    // Subtract the share from the member's balance
            }
            //Classic for-loop version:
            //for (Member m : group.getMembers()) {
            //    long share = expense.getSharesCents().get(m);
            //    m.adjustBalance(-share);
            //}
        }
    }
}
