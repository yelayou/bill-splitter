package com.billsplitter.model;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Splits an expense equally among selected members only; everyone else's share is $0.
 * <p>
 * Leftover cents go to the payer if the payer is selected, otherwise to the first
 * selected member, so they always land on someone who shares the cost.
 */
public class SelectedSplit implements SplitStrategy {

    /** Text shown to the user; also used by the menu before any strategy exists. */
    public static final String LABEL = "Equally among selected members";

    /** The members sharing the cost, in member order. Read-only. */
    private final List<Member> selected;

    /**
     * Creates a split among selected members.
     *
     * @param selected the members sharing the cost; at least one, no duplicates
     * @throws IllegalArgumentException if the list is empty or has duplicates
     */
    public SelectedSplit(List<Member> selected) {
        if (selected == null || selected.isEmpty()) {
            throw new IllegalArgumentException("Select at least one member.");
        }
        // A Set keeps only unique items, so a smaller size means the list had duplicates.
        if (new HashSet<>(selected).size() != selected.size()) {
            throw new IllegalArgumentException("A member was selected more than once.");
        }
        // List.copyOf makes a read-only copy: later changes to the caller's list cannot change this split.
        this.selected = List.copyOf(selected);
    }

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
     * Divides an amount equally among the selected members.
     * <p>
     * Example: 1000 cents, Alice and Carol selected, Bob paying, gives Alice 500, Bob 0, Carol 500.
     *
     * @param amountCents the total in cents
     * @param members     all members of the group, in order
     * @param payer       the member who paid
     * @return a share for every member (0 if not selected), in member order;
     *         the shares add up to {@code amountCents}
     * @throws IllegalArgumentException if a selected member is not in {@code members}
     */
    @Override
    public Map<Member, Long> split(long amountCents, List<Member> members, Member payer) {
        if (!members.containsAll(selected)) {
            throw new IllegalArgumentException("Every selected member must be in the group.");
        }
        // Same integer division as EqualSplit, but over the selected members only.
        long baseShare = amountCents / selected.size();
        long leftover = amountCents % selected.size();

        // Keeps insertion order, so shares print in the same order as the members.
        Map<Member, Long> shares = new LinkedHashMap<>();
        for (Member m : members) {
            shares.put(m, selected.contains(m) ? baseShare : 0L);
        }
        // Leftover cents go to the payer only if the payer shares the cost.
        // If the payer is not in the selected list, the first selected member gets the leftover.
        Member getsLeftover = selected.contains(payer) ? payer : selected.get(0);
        shares.put(getsLeftover, baseShare + leftover);
        return shares;
    }
}
