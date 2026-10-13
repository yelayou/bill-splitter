package com.billsplitter.model;

/**
 * A person in a group. Holds the member's name and running balance in cents.
 * <p>
 * Balance sign convention: positive = the group owes this member money,
 * negative = this member owes the group money.
 */
public class Member {

    /** Display name; fixed once the member is created. */
    private final String name;

    /** Net balance in cents (1250 = $12.50). */
    private long balanceCents;

    /**
     * Creates a member with a zero balance.
     *
     * @param name the member's name; surrounding spaces are trimmed
     * @throws IllegalArgumentException if the name is null or blank
     */
    public Member(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Member name cannot be empty.");
        }
        this.name = name.trim();
        this.balanceCents = 0;
    }

    /**
     * Returns the member's trimmed name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the member's current net balance.
     *
     * @return the balance in cents; positive = owed money, negative = owes money
     */
    public long getBalanceCents() {
        return balanceCents;
    }

    /**
     * Adds an amount to the balance. Use a negative amount to subtract.
     *
     * @param adjCents the change in cents
     */
    public void adjustBalance(long adjCents) {
        balanceCents += adjCents;
    }

    /**
     * Sets the balance back to zero, before balances are recalculated from all expenses.
     */
    public void resetBalance() {
        balanceCents = 0;
    }

    /**
     * Checks whether this member has the given name, ignoring case and surrounding spaces.
     * Used to keep names unique in a group ("Bob" and "bob" count as the same person).
     *
     * @param otherName the name to compare
     * @return {@code true} if the names match
     */
    public boolean hasName(String otherName) {
        return otherName != null && name.equalsIgnoreCase(otherName.trim());
    }

    /**
     * Returns the member's name, so a member prints nicely in menus and reports.
     *
     * @return the name
     */
    @Override
    public String toString() {
        return name;
    }
}
