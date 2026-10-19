package com.billsplitter.model;

/**
 * One suggested payment that helps settle a group: {@code from} pays {@code to}.
 * <p>
 * A record (Java 16+) is a compact, immutable data class. From this one line the compiler
 * generates the private final fields, the constructor, the getters {@code from()},
 * {@code to()} and {@code amountCents()}, plus {@code equals}, {@code hashCode} and {@code toString}.
 *
 * @param from        the member who pays (currently owes money)
 * @param to          the member who receives (is currently owed money)
 * @param amountCents how much to pay, in cents; always more than 0
 */
public record Settlement(Member from, Member to, long amountCents) {

    /**
     * Compact constructor: runs before the fields are set, so it is the place for validation.
     * (No parameter list is written; the record's components are used automatically.)
     *
     * @throws IllegalArgumentException if a member is missing, both are the same, or the amount is not positive
     */
    public Settlement {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Both members are required.");
        }
        if (from == to) {
            throw new IllegalArgumentException("A member cannot pay themselves.");
        }
        if (amountCents <= 0) {
            throw new IllegalArgumentException("A payment must be more than $0.00.");
        }
    }
}
