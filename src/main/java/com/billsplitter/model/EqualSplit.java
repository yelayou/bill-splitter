package com.billsplitter.model;

import java.util.List;

/**
 * Splits an expense equally among all members. Leftover cents (when the amount
 * doesn't divide evenly) go to the payer's share.
 */
public class EqualSplit extends AbstractEvenSplit {

    /**
     * Text shown to the user; also used by the menu before any strategy exists.
     */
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
     * Returns the list of members who share the cost: all members of the group.
     * The step that {@link AbstractEvenSplit#split} calls first: who shares the cost.
     *
     * @param members the list of all members
     * @return all members of the group
     */
    @Override
    protected List<Member> getSharers(List<Member> members) {
        return members;
    }
}
