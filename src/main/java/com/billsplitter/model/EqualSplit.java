package com.billsplitter.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Splits an expense equally among all members. Leftover cents (when the amount
 * doesn't divide evenly) go to the payer's share.
 */
public class EqualSplit implements SplitStrategy {

    /** Text shown to the user; also used by the menu before any strategy exists. */
    public static final String LABEL = "Equally among all";

    /**
     * Returns the text shown to the user.
     *
     * @return {@value #LABEL}
     */
    @Override
    public String getLabel() {
        return LABEL;
    }

    /**
     * Divides an amount equally.
     * <p>
     * Example: 1000 cents among 3 members, Alice paying, gives Alice 334, Bob 333, Carol 333.
     *
     * @param amountCents the total in cents
     * @param members     the members sharing the cost
     * @param payer       the member who gets the leftover cents; must be in {@code members}
     * @return each member's share, in member order; the shares add up to {@code amountCents}
     */
    @Override
    public Map<Member, Long> split(long amountCents, List<Member> members, Member payer) {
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
}
