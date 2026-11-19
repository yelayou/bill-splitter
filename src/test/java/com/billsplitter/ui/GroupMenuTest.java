package com.billsplitter.ui;

import com.billsplitter.OutputCapture;
import com.billsplitter.model.CustomSplit;
import com.billsplitter.model.EqualSplit;
import com.billsplitter.model.Expense;
import com.billsplitter.model.Group;
import com.billsplitter.model.Member;
import com.billsplitter.service.ExpenseService;
import com.billsplitter.service.GroupService;
import com.billsplitter.service.SettlementService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link GroupMenu}: each test scripts a session on the group screen
 * ("\n" = Enter), runs it against real services, then checks the expenses, the balances
 * and the text printed.
 * <p>
 * Every test uses the four-member "Weekend trip" group from the Terminal UI Template.
 */
class GroupMenuTest {

    /** Captures what the menu prints. */
    private final OutputCapture console = new OutputCapture();

    /** Real services: the menu is tested together with the logic it calls. */
    private final ExpenseService expenseService = new ExpenseService();

    /** The group every session works on. */
    private Group group;

    // The members, in group order: menu number 1 = alex, 2 = sarah, 3 = john, 4 = david.
    private Member alex;
    private Member sarah;
    private Member john;
    private Member david;

    @BeforeEach
    void setUp() {
        group = new GroupService().createGroup("Weekend trip", List.of("Alex", "Sarah", "John", "David"));
        List<Member> members = group.getMembers();
        alex = members.get(0);
        sarah = members.get(1);
        john = members.get(2);
        david = members.get(3);
        console.start();
    }

    @AfterEach
    void tearDown() {
        console.stop();
    }

    /**
     * Runs the group screen with a scripted session, as if the user typed it.
     *
     * @param script every line the user types, each ending with "\n"
     */
    private void runSession(String script) {
        new GroupMenu(new ConsoleInput(new Scanner(script)), group, expenseService, new SettlementService()).run();
    }

    /** Adds the four expenses from the Terminal UI Template ($450 in total), split equally. */
    private void addTemplateExpenses() {
        expenseService.addExpense(group, "Groceries", 12000, alex, new EqualSplit());
        expenseService.addExpense(group, "Hotel", 20000, sarah, new EqualSplit());
        expenseService.addExpense(group, "Fuel", 8000, john, new EqualSplit());
        expenseService.addExpense(group, "Dinner", 5000, david, new EqualSplit());
    }

    @Test
    void addExpenseSplitEquallyUpdatesBalances() {
        // 1 = Add expense, description, amount, payer 1 (Alex), split 1 (equally), then 0 = Back.
        runSession("1\nGroceries\n120\n1\n1\n0\n");

        assertEquals(1, group.getExpenses().size());
        // $120 / 4 = $30 each. Alex paid $120 and owes $30 of it, so he is owed $90.
        assertEquals(9000, alex.getBalanceCents());
        assertEquals(-3000, sarah.getBalanceCents());
        assertTrue(console.text().contains("✔ Added \"Groceries\": $120.00 paid by Alex"));
    }

    @Test
    void addExpenseSplitAmongSelectedReAsksWhenNobodyIsSelected() {
        // Payer 2 (Sarah), split 2 (selected). First round: n for everyone, so the menu asks again.
        // Second round: Alex y, Sarah n, John y, David n.
        runSession("1\nTaxi\n30\n2\n2\nn\nn\nn\nn\ny\nn\ny\nn\n0\n");

        assertTrue(console.text().contains("⚠ Select at least one member."));
        // Only Alex and John share the $30: $15 each. Sarah paid but isn't sharing; David is untouched.
        assertEquals(3000, sarah.getBalanceCents());
        assertEquals(-1500, alex.getBalanceCents());
        assertEquals(-1500, john.getBalanceCents());
        assertEquals(0, david.getBalanceCents());
    }

    @Test
    void addExpenseWithCustomSharesRetriesBadAmountsAndWrongTotal() {
        // Amount: "abc" is rejected, "0" is too small, then 200. Payer 1 (Alex), split 3 (custom).
        // First round of shares adds up to $190, not $200, so all four shares are asked again.
        runSession("1\nHotel\nabc\n0\n200\n1\n3\n50\n50\n50\n40\n50\n50\n50\n50\n0\n");

        String printed = console.text();
        assertTrue(printed.contains("✖ Amount must be more than $0.00."));
        assertTrue(printed.contains("✖ Shares add up to $190.00, but the total is $200.00. Please try again."));
        Expense hotel = group.getExpenses().getFirst();
        assertEquals(5000, hotel.getSharesCents().get(david));
        assertEquals(15000, alex.getBalanceCents());
    }

    @Test
    void emptyGroupWarnsOnEveryViewAndEdit() {
        // 2 = View expenses, 4 = View balances, 5 = Settle up (each waits for Enter), 3 = Edit or delete.
        runSession("2\n\n4\n\n5\n\n3\n0\n");

        String printed = console.text();
        assertTrue(printed.contains("⚠ No expenses yet. Add one with option 1."));
        assertTrue(printed.contains("⚠ No expenses yet, so everyone is settled."));
        assertTrue(printed.contains("Total expenses                             $0.00"));
    }

    @Test
    void viewScreensShowTablesBalancesAndSettlements() {
        addTemplateExpenses();

        // 2 = View expenses, 4 = View balances, 5 = Settle up, each followed by Enter; then 0 = Back.
        runSession("2\n\n4\n\n5\n\n0\n");

        String printed = console.text();
        // Expense table, with the amount right-aligned so the decimal points line up.
        assertTrue(printed.contains("│ 3 │ Fuel        │ John    │  $80.00 │ Equally among all │"));
        assertTrue(printed.contains("Total spent                              $450.00"));
        // Balances: each person's share is $112.50, so Sarah (paid $200) is owed $87.50.
        assertTrue(printed.contains("│ Sarah  │     +$87.50 │ is owed │"));
        assertTrue(printed.contains("│ David  │     -$62.50 │ owes    │"));
        // Settle up: largest debtor pays largest creditor first.
        assertTrue(printed.contains("David pays Sarah                          $62.50"));
        assertTrue(printed.contains("3 payments settle all balances."));
    }

    @Test
    void settleUpWithOneDebtorNeedsOnePayment() {
        // Alex pays $40, but Sarah's custom share is the whole $40: she owes Alex everything.
        Map<Member, Long> shares = new LinkedHashMap<>();
        shares.put(alex, 0L);
        shares.put(sarah, 4000L);
        shares.put(john, 0L);
        shares.put(david, 0L);
        expenseService.addExpense(group, "Concert", 4000, alex, new CustomSplit(shares));

        runSession("5\n\n0\n");

        assertTrue(console.text().contains("Sarah pays Alex"));
        assertTrue(console.text().contains("1 payment settles all balances."));
    }

    @Test
    void settleUpWhenEveryoneIsEvenNeedsNoPayments() {
        // Alex pays $40 and his custom share is the whole $40: nobody owes anybody.
        Map<Member, Long> shares = new LinkedHashMap<>();
        shares.put(alex, 4000L);
        shares.put(sarah, 0L);
        shares.put(john, 0L);
        shares.put(david, 0L);
        expenseService.addExpense(group, "Gift", 4000, alex, new CustomSplit(shares));

        runSession("5\n\n0\n");

        assertTrue(console.text().contains("✔ Everyone is already settled. No payments needed."));
    }

    @Test
    void editExpenseReplacesItsDetails() {
        addTemplateExpenses();

        // 3 = Edit or delete, expense 1, action 1 (Edit), then new details: Food, $100, payer 2 (Sarah), split 1.
        runSession("3\n1\n1\nFood\n100\n2\n1\n0\n");

        Expense edited = group.getExpenses().getFirst();
        assertEquals("Food", edited.getDescription());
        assertEquals(10000, edited.getAmountCents());
        assertSame(sarah, edited.getPayer());
        assertEquals(4, group.getExpenses().size()); // Replaced, not added.
        assertTrue(console.text().contains("✔ Updated \"Food\": $100.00 paid by Sarah"));
    }

    @Test
    void deleteExpenseOnlyAfterYes() {
        addTemplateExpenses();

        // First: expense 1, Delete, "n" keeps it. Then: expense 1, Delete, "y" removes it.
        runSession("3\n1\n2\nn\n3\n1\n2\ny\n0\n");

        String printed = console.text();
        assertTrue(printed.contains("⚠ Not deleted."));
        assertTrue(printed.contains("✔ Deleted \"Groceries\". Balances updated."));
        assertEquals(3, group.getExpenses().size());
        assertEquals("Hotel", group.getExpenses().getFirst().getDescription());
    }

    @Test
    void cancelLeavesExpensesUnchanged() {
        addTemplateExpenses();

        // Cancel at the expense number (0), then pick expense 1 and cancel at the action (0).
        runSession("3\n0\n3\n1\n0\n0\n");

        assertEquals(4, group.getExpenses().size());
        assertEquals("Groceries", group.getExpenses().getFirst().getDescription());
    }

    @Test
    void invalidChoiceShowsErrorAndRepeatsMenu() {
        runSession("9\n0\n");

        assertTrue(console.text().contains("✖ Invalid choice \"9\". Please enter a number from 0 to 5."));
    }

    @Test
    void actionsChosenCountsOnlyValidActions() {
        // 2 = View expenses (+ Enter), 4 = View balances (+ Enter), 9 = invalid, 0 = Back.
        runSession("2\n\n4\n\n9\n0\n");

        // The group screen is printed before every choice, so the counter is shown 4 times:
        // at the start (0), after 2 (1), after 4 (2), and after the invalid 9 (still 2).
        // 0 (Back) leaves the menu, so nothing is printed after it.
        assertEquals(List.of(0, 1, 2, 2), actionsChosenShown());
    }

    /**
     * Reads every "Actions chosen" value printed during the session, in order.
     * The value is pushed to the right of the line, so a regex skips the spaces in between.
     *
     * @return the counter values, in the order they were printed
     */
    private List<Integer> actionsChosenShown() {
        Matcher matcher = Pattern.compile("Actions chosen\\s+(\\d+)").matcher(console.text());
        List<Integer> values = new ArrayList<>();
        // find() moves to the next match each time; group(1) is the number in the brackets.
        while (matcher.find()) {
            values.add(Integer.parseInt(matcher.group(1)));
        }
        return values;
    }
}
