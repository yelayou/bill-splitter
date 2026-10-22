package com.billsplitter.ui;

import com.billsplitter.model.Member;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Small text helpers shared by the console menus.
 */
final class JoinText {

    /** Utility class: no instances. */
    private JoinText() {
    }

    /**
     * Joins member names with commas, for example "Alice, Bob, Carol".
     *
     * @param members the members to list
     * @return the names separated by ", "
     */
    static String joinNames(List<Member> members) {
        // Method reference: turn each Member into its name, then join with ", "
        return members.stream()
                .map(Member::getName)
                .collect(Collectors.joining(", "));

        /* Classic way: build a StringBuilder and append each name with a comma in between.
        StringBuilder result = new StringBuilder();
        for (Member m : members) {
            if (result.length() > 0) {
                result.append(", ");
            }
            result.append(m.getName());
        }
        return result.toString();
        */
    }
}
