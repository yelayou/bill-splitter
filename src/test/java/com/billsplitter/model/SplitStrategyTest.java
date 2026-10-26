package com.billsplitter.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Contract test for every {@link SplitStrategy}: whatever the strategy,
 * the shares must cover every member and add up to the total.
 */
class SplitStrategyTest {

    private final Member alice = new Member("Alice");
    private final Member bob = new Member("Bob");
    private final Member carol = new Member("Carol");
    private final List<Member> members = List.of(alice, bob, carol);

    @Test
    void everyStrategyProducesSharesThatAddUpToTotal() {
        long amountCents = 1000;
        // Polymorphism: one list, declared with the interface type, holding different classes.
        List<SplitStrategy> strategies = List.of(
                new EqualSplit(),
                new SelectedSplit(List.of(bob, carol)),
                new CustomSplit(Map.of(alice, 200L, bob, 300L, carol, 500L)));

        for (SplitStrategy strategy : strategies) {
            // The same call runs different code for each strategy.
            Map<Member, Long> shares = strategy.split(amountCents, members, alice);

            long sum = 0;
            for (long share : shares.values()) {
                sum += share;
            }
            assertEquals(amountCents, sum, strategy.getLabel());
            assertEquals(members.size(), shares.size(), strategy.getLabel());
        }
    }
}
