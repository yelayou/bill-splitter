package com.billsplitter.model;

import java.util.HashSet;
import java.util.List;

/**
 * Splits an expense equally among selected members only; everyone else's share is $0.
 * <p>
 * Leftover cents go to the payer if the payer is selected, otherwise to the first
 * selected member, so they always land on someone who shares the cost.
 */
public class SelectedSplit extends AbstractEvenSplit {

    /**
     * Text shown to the user; also used by the menu before any strategy exists.
     */
    public static final String LABEL = "Equally among selected members";

    /**
     * The members sharing the cost, in member order. Read-only.
     */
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
     * Returns the list of members who share the cost: only the selected members.
     * The step that {@link AbstractEvenSplit#split} calls first: who shares the cost.
     *
     * @param members the list of all members
     * @return the selected members
     * @throws IllegalArgumentException if any selected member is not in the group
     */
    @Override
    protected List<Member> getSharers(List<Member> members) {
        if (!members.containsAll(selected)) {
            throw new IllegalArgumentException("Every selected member must be in the group.");
        }
        return selected;
    }
}
