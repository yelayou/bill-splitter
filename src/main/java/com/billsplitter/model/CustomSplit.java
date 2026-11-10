package com.billsplitter.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Splits an expense by amounts typed in for each member. The shares must add up to the total.
 * <p>
 * Unlike {@link EqualSplit}, this strategy has state: the shares are given to the
 * constructor, and {@link #split} only checks and returns them.
 */
public class CustomSplit implements SplitStrategy {

    /** Text shown to the user; also used by the menu before any strategy exists. */
    public static final String LABEL = "Custom amounts";

    /** Each member's share in cents, in member order. Read-only. */
    private final Map<Member, Long> sharesCents;

    /**
     * Creates a custom split.
     *
     * @param sharesCents each member's share in cents
     * @throws IllegalArgumentException if no shares are given
     */
    public CustomSplit(Map<Member, Long> sharesCents) {
        if (sharesCents == null || sharesCents.isEmpty()) {
            throw new IllegalArgumentException("Custom shares are required.");
        }
        // Defensive copy: later changes to the caller's map cannot change this split.
        this.sharesCents = Collections.unmodifiableMap(new LinkedHashMap<>(sharesCents));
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
     * Returns the shares given to the constructor, after checking they add up to the total.
     * {@code members} and {@code payer} are not needed here: the interface passes them
     * because other strategies (like {@link EqualSplit}) do need them.
     *
     * @param amountCents the total in cents
     * @param members     not used
     * @param payer       not used
     * @return a copy of the shares, in member order
     * @throws IllegalArgumentException if the shares don't add up to {@code amountCents}
     */
    @Override
    public Map<Member, Long> split(long amountCents, List<Member> members, Member payer) {
        long sum = 0;
        for (long share : sharesCents.values()) {
            sum += share;
        }
        if (sum != amountCents) {
            throw new IllegalArgumentException("Shares add up to " + sum
                    + " cents, but the expense is " + amountCents + " cents.");
        }
        return new LinkedHashMap<>(sharesCents); // Defensive copy: later changes to the caller's map cannot change this split.
    }
}
