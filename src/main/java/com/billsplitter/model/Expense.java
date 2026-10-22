package com.billsplitter.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A single shared expense: description, amount in cents, payer and how it is split.
 * <p>
 * Expenses are immutable: every field is final and the shares map is read-only.
 * To "edit" an expense, the service replaces it with a new one.
 */
public class Expense {

    /** What the money was spent on, for example "Dinner". */
    private final String description;

    /** Total amount in cents. */
    private final long amountCents;

    /** The member who paid the whole amount. */
    private final Member payer;

    /** How the amount was divided. Stored as the interface type, so any strategy fits. */
    private final SplitStrategy splitStrategy;

    /** How much each member owes for this expense, in cents. Adds up to {@code amountCents}. */
    private final Map<Member, Long> sharesCents;

    /**
     * Creates an expense.
     *
     * @param description   what the money was spent on
     * @param amountCents   the total in cents; must be more than 0
     * @param payer         the member who paid
     * @param splitStrategy how the amount was divided
     * @param sharesCents   each member's share in cents; must add up to {@code amountCents}
     * @throws IllegalArgumentException if any value is missing or invalid
     */
    public Expense(String description, long amountCents, Member payer,
                   SplitStrategy splitStrategy, Map<Member, Long> sharesCents) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be more than $0.00.");
        }
        if (payer == null || splitStrategy == null || sharesCents == null || sharesCents.isEmpty()) {
            throw new IllegalArgumentException("Payer, split type and shares are required.");
        }
        checkShares(amountCents, sharesCents);
        this.description = description.trim();
        this.amountCents = amountCents;
        this.payer = payer;
        this.splitStrategy = splitStrategy;
        // Defensive copy into a LinkedHashMap to keep the members' order, then wrap it read-only.
        this.sharesCents = Collections.unmodifiableMap(new LinkedHashMap<>(sharesCents));
    }

    /**
     * Returns what the money was spent on.
     *
     * @return the trimmed description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the total amount.
     *
     * @return the amount in cents
     */
    public long getAmountCents() {
        return amountCents;
    }

    /**
     * Returns the member who paid.
     *
     * @return the payer
     */
    public Member getPayer() {
        return payer;
    }

    /**
     * Returns how the amount was divided.
     *
     * @return the split strategy
     */
    public SplitStrategy getSplitStrategy() {
        return splitStrategy;
    }

    /**
     * Returns each member's share.
     *
     * @return a read-only map from member to share in cents, in member order
     */
    public Map<Member, Long> getSharesCents() {
        return sharesCents;
    }

    /**
     * Throws if a share is negative or the shares do not add up to the total.
     *
     * @param amountCents the expected total
     * @param sharesCents the shares to check
     */
    private static void checkShares(long amountCents, Map<Member, Long> sharesCents) {
        long sum = 0;
        for (long share : sharesCents.values()) {
            if (share < 0) {
                throw new IllegalArgumentException("A share cannot be negative.");
            }
            sum += share;
        }
        if (sum != amountCents) {
            throw new IllegalArgumentException("Shares add up to " + sum
                    + " cents, but the expense is " + amountCents + " cents.");
        }
    }
}
