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
        return joinNames(members, ", ");
    }

    /**
     * Joins member names with any separator, for example " · " for "Alice · Bob · Carol".
     *
     * @param members   the members to list
     * @param separator the text placed between two names
     * @return the names separated by {@code separator}
     */
    static String joinNames(List<Member> members, String separator) {
        // Method reference: turn each Member into its name, then join with the separator
        return members.stream()
                .map(Member::getName)
                .collect(Collectors.joining(separator));

        /* Classic way: build a StringBuilder and append each name with a comma in between.
        StringBuilder result = new StringBuilder();
        for (Member m : members) {
            if (result.length() > 0) {
                result.append(separator);
            }
            result.append(m.getName());
        }
        return result.toString();
        */
    }
}
