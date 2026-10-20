package com.billsplitter.model;

import java.util.List;
import java.util.Map;

/**
 * A way of dividing an expense between members (the Strategy design pattern).
 * <p>
 * Each implementation works out the shares in its own way, and code that uses a
 * {@code SplitStrategy} never needs to know which one it has. To add a new split type,
 * write a new class that implements this interface: no existing class has to change.
 */
public interface SplitStrategy {

    /**
     * Returns the text shown to the user, for example in the expense list.
     *
     * @return the display label
     */
    String getLabel();

    /**
     * Divides an amount between members.
     *
     * @param amountCents the total in cents; more than 0
     * @param members     the group's members, in order
     * @param payer       the member who paid; must be in {@code members}
     * @return each member's share in cents, in member order; the shares add up to {@code amountCents}
     * @throws IllegalArgumentException if the amount cannot be split this way
     */
    Map<Member, Long> split(long amountCents, List<Member> members, Member payer);
}
