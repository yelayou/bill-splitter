package com.billsplitter.model;

/**
 * How an expense is divided between the members of a group.
 */
public enum SplitType {

    /** Everyone in the group pays the same share. */
    EQUAL_ALL("Equally among all"),

    /** Each member's share is typed in; the shares must add up to the total. */
    CUSTOM("Custom amounts");

    /** Text shown to the user, for example in the expense list. */
    private final String label;

    /**
     * Creates a split type with its display text.
     *
     * @param label the text shown to the user
     */
    SplitType(String label) {
        this.label = label;
    }

    /**
     * Returns the text shown to the user.
     *
     * @return the display label
     */
    public String getLabel() {
        return label;
    }
}
