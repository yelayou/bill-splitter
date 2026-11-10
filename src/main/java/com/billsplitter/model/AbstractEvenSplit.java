package com.billsplitter.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A base class for split strategies that divide an amount evenly among members.
 * <p>
 * Subclasses provide the list of members who share the cost, and this class
 * implements the common logic for splitting the amount and handling leftover cents.
 */
public abstract class AbstractEvenSplit implements SplitStrategy {

    /**
     * Returns the list of members who share the cost.
     *<p>
     * @param members the list of all members
     * @return a non-empty list of members who share the cost, in member order
     * @throws IllegalArgumentException if members are invalid (for example, if a selected member is not in the group)
     */
    protected abstract List<Member> getSharers(List<Member> members);

    /**
     * Splits an amount evenly among the members who share the cost.
     * Final so subclasses cannot override it: they provide the sharers, and this class does the rest.
     *<p>
     * @param amountCents the total in cents
     * @param members     all members of the group, in order
     * @param payer       the member who gets the leftover cents if they share the cost
     * @return each member's share, in member order; the shares add up to {@code amountCents}
     * @throws IllegalArgumentException if {@link #getSharers(List)} rejects invalid members
     */
    @Override
    public final Map<Member, Long> split(long amountCents, List<Member> members, Member payer) {
        // Get the members who share the cost, as determined by the subclass.
        List<Member> sharers = getSharers(members);

        // Integer division drops the remainder: 1000 / 3 = 333, and 1000 % 3 = 1 is left over.
        long baseShare = amountCents / sharers.size();
        long leftover = amountCents % sharers.size();

        // Loop over all members, so everyone has an entry, in member order: sharers pay baseShare, others $0.
        // LinkedHashMap keeps insertion order, so shares print in the same order as the members.
        Map<Member, Long> shares = new LinkedHashMap<>();
        for (Member m : members) {
            shares.put(m, sharers.contains(m) ? baseShare : 0L);
        }

        // Leftover cents go to the payer only if the payer shares the cost.
        // Otherwise, the first sharer gets them, so they always land on someone who shares.
        Member getsLeftover = sharers.contains(payer) ? payer : sharers.getFirst();
        shares.put(getsLeftover, baseShare + leftover);
        return shares;
    }
}
