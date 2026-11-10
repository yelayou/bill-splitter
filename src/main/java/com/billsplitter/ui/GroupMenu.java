package com.billsplitter.ui;

import com.billsplitter.model.*;
//import com.billsplitter.model.EqualSplit;
//import com.billsplitter.model.Expense;
//import com.billsplitter.model.Group;
//import com.billsplitter.model.Member;
//import com.billsplitter.model.Settlement;
//import com.billsplitter.model.SplitStrategy;
import com.billsplitter.service.*;
//import com.billsplitter.service.SettlementService;
import com.billsplitter.util.MoneyFormatter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The group details screen: members, summary and actions for expenses, balances and settle up.
 */
public class GroupMenu {

    /** Reads and validates everything the user types. */
    private final ConsoleInput input;

    /** The group this menu works on. */
    private final Group group;

    /** Adds expenses and keeps balances up to date. */
    private final ExpenseService expenseService;

    /** Works out the payments that settle the group. */
    private final SettlementService settlementService;

    /** The number of options in the menu.*/
    private int SelectedOptionCount;

    /**
     * Creates the menu for one group.
     *
     * @param input             the console input shared by all menus
     * @param group             the group to work on
     * @param expenseService    the service that adds expenses
     * @param settlementService the service that suggests settlement payments
     */
    public GroupMenu(ConsoleInput input, Group group, ExpenseService expenseService,
                     SettlementService settlementService) {
        this.input = input;
        this.group = group;
        this.expenseService = expenseService;
        this.settlementService = settlementService;
        this.SelectedOptionCount = 0;
    }

    /**
     * Shows the menu and handles choices until the user picks {@code 0} (Back).
     */
    public void run() {
        boolean running = true;
        while (running) {
            printOptions();
            String choice = input.readLine("Enter your choice: ");
            switch (choice) {
                case "1" -> {
                    this.SelectedOptionCount++;
                    addExpense();
                }
                case "2" -> {
                    viewExpenses();
                    this.SelectedOptionCount++;
                    input.waitForEnter();
                }
                case "3" -> {
                    this.SelectedOptionCount++;
                    editOrDeleteExpense();
                }
                case "4" -> {
                    this.SelectedOptionCount++;
                    viewBalances();
                    input.waitForEnter();
                }
                case "5" -> {
                    this.SelectedOptionCount++;
                    settleUp();
                    input.waitForEnter();
                }
                case "0" -> running = false;
                default -> ConsoleMessages.printError("Invalid choice \"" + choice + "\". Please enter a number from 0 to 5.");
            }
        }
    }

    /**
     * Prints the group details screen: members, a short summary and the list of actions.
     */
    private void printOptions() {
        List<Expense> expenses = group.getExpenses();
        Screen.printHeader(group.getName());
        Screen.printSummaryLine("Number of selected options", String.valueOf(this.SelectedOptionCount));
        Screen.printSection("Members");
        ConsoleMessages.printInfo(JoinText.joinNames(group.getMembers(), " · "));
        Screen.printSection("Summary");
        Screen.printSummaryLine("Total expenses", MoneyFormatter.format(totalCents(expenses)));
        Screen.printSummaryLine("Number of expenses", String.valueOf(expenses.size()));
        Screen.printSection("Actions");
        ConsoleMessages.printOption(1, "Add expense");
        ConsoleMessages.printOption(2, "View expenses");
        ConsoleMessages.printOption(3, "Edit or delete expense");
        ConsoleMessages.printOption(4, "View balances");
        ConsoleMessages.printOption(5, "Settle up");
        ConsoleMessages.printOption(0, "Back to home");
        ConsoleMessages.printInfo();
    }

    /**
     * Asks for the expense details and split type, then adds the expense.
     */
    private void addExpense() {
        // The service has the final say; show its message if it rejects anything.
        try {
            Expense expense = readExpense();
            expenseService.addExpense(group, expense);
            printExpense("Added", expense);     // Show a summary of the new expense
        } catch (IllegalArgumentException e) {
            ConsoleMessages.printError("Could not add expense: " + e.getMessage());
        }
    }

    /**
     * Asks for every detail of an expense and builds it (without storing it).
     * Used by both Add and Edit.
     *
     * @return the new expense
     * @throws IllegalArgumentException if the service rejects the details
     */
    private Expense readExpense() {
        String description = input.readNonBlank("Description: ");
        long amountCents = readPositiveAmount();
        Member payer = readPayer();

        // Ask for the split type and create the appropriate split strategy.
        SplitStrategy splitStrategy = readSplitStrategy(amountCents);

        // The service only sees the SplitStrategy interface, whichever split was chosen.
        return expenseService.createExpense(group, description, amountCents, payer, splitStrategy);
    }

    /**
     * Lets the user pick an expense by number, then edit it (re-enter all details) or delete it.
     */
    private void editOrDeleteExpense() {
        List<Expense> expenses = group.getExpenses();
        if (expenses.isEmpty()) {
            ConsoleMessages.printWarning("No expenses yet. Add one with option 1.");
            return;
        }
        printExpenseTable(expenses);
        int number = input.readInt("Expense number (0 to cancel): ", 0, expenses.size());
        if (number == 0) {
            return;
        }
        // The table numbers expenses from 1, but the list index starts at 0.
        int index = number - 1;
        Expense chosen = expenses.get(index);

        ConsoleMessages.printOption(1, "Edit");
        ConsoleMessages.printOption(2, "Delete");
        ConsoleMessages.printOption(0, "Cancel");
        int action = input.readInt("Choose: ", 0, 2);
        try {
            if (action == 1) {
                ConsoleMessages.printInfo("Enter the new details for \"" + chosen.getDescription() + "\":");
                Expense updated = readExpense();
                expenseService.updateExpense(group, index, updated);
                printExpense("Updated", updated);
            } else if (action == 2) {
                if (input.readYesNo("Delete \"" + chosen.getDescription() + "\"? (y/n): ")) {
                    Expense deleted = expenseService.deleteExpense(group, index);
                    ConsoleMessages.printSuccess("Deleted \"" + deleted.getDescription() + "\". Balances updated.");
                } else {
                    ConsoleMessages.printWarning("Not deleted.");
                }
            }
        } catch (IllegalArgumentException e) {
            ConsoleMessages.printError("Could not change expense: " + e.getMessage());
        }
    }

    /**
     * Asks how to split the expense and creates the matching strategy.
     * This is the only place in the app that knows the concrete strategy classes:
     * everything after it works with the {@link SplitStrategy} interface.
     *
     * @param amountCents the expense total, needed to ask for custom shares
     * @return the chosen split strategy
     */
    private SplitStrategy readSplitStrategy(long amountCents) {
        ConsoleMessages.printInfo("How should it be split?");
        ConsoleMessages.printOption(1, EqualSplit.LABEL);
        ConsoleMessages.printOption(2, SelectedSplit.LABEL);
        ConsoleMessages.printOption(3, CustomSplit.LABEL);
        int choice = input.readInt("Split type: ", 1, 3);

        /* The switch expression returns a SplitStrategy, which is either an EqualSplit or a CustomSplit.
         * The service only sees the SplitStrategy interface, so it does not know which concrete class was chosen.
         * This is polymorphism: the service can call getLabel() and split() on the interface,
         * and the correct version runs depending on the actual class of the object at runtime.
         */
        return switch (choice) {
            // No state: EqualSplit always splits evenly, so the constructor takes no arguments.
            case 1 -> new EqualSplit();
            // SelectedSplit needs to know who shares the cost, so readSelectedMembers() asks for them.
            case 2 -> new SelectedSplit(readSelectedMembers());
            // CustomSplit needs the shares to be given to the constructor, so readCustomShares() asks for them.
            case 3 -> new CustomSplit(readCustomShares(amountCents));
            // readInt only returns 1 to 3, so this line never runs; the compiler needs it for an int switch.
            default -> throw new IllegalStateException("Unexpected split choice: " + choice);
        };
    }

    /**
     * Asks, member by member, who shares the expense, until at least one member is selected.
     *
     * @return the selected members, in member order
     */
    private List<Member> readSelectedMembers() {
        while (true) {
            ConsoleMessages.printInfo("Who shares this expense?");
            List<Member> selected = new ArrayList<>();
            for (Member m : group.getMembers()) {
                if (input.readYesNo("  Include " + m.getName() + "? (y/n): ")) {
                    selected.add(m);
                }
            }
            if (!selected.isEmpty()) {
                return selected;
            }
            // Nobody selected: ask again, since an expense must be shared by someone.
            ConsoleMessages.printWarning("Select at least one member.");
        }
    }

    /**
     * Asks for each member's share until the shares add up to the total.
     * The prompt shows how much is still left to assign.
     *
     * @param amountCents the expense total in cents
     * @return each member's share in cents, in member order
     */
    private Map<Member, Long> readCustomShares(long amountCents) {
        while (true) {
            ConsoleMessages.printInfo("Enter each member's share (total " + MoneyFormatter.format(amountCents) + "):");
            Map<Member, Long> shares = new LinkedHashMap<>(); // Keep the member order the same as the group.
            long sum = 0;
            for (Member m : group.getMembers()) {
                long remaining = amountCents - sum;
                long share = input.readAmount("  " + m.getName()
                        + " (" + MoneyFormatter.format(remaining) + " left): $");
                shares.put(m, share);
                sum += share;
            }
            // Check the total after all shares are entered.
            if (sum == amountCents) {
                return shares;
            }

            // Wrong total: start the whole list again, so the user sees every share fresh.
            ConsoleMessages.printError("Shares add up to " + MoneyFormatter.format(sum)
                    + ", but the total is " + MoneyFormatter.format(amountCents) + ". Please try again.");
        }
    }

    /**
     * Prints a summary of an expense that was just added or updated.
     *
     * @param action  what happened, for example "Added" or "Updated"
     * @param expense the expense
     */
    private void printExpense(String action, Expense expense) {
        ConsoleMessages.printSuccess(action + " \"" + expense.getDescription() + "\": "
                + MoneyFormatter.format(expense.getAmountCents())
                + " paid by " + expense.getPayer().getName());
        // Polymorphism: getLabel() runs EqualSplit's or CustomSplit's version, decided at runtime.
        ConsoleMessages.printInfo("Split: " + expense.getSplitStrategy().getLabel());
        ConsoleMessages.printInfo("Shares: " + describeShares(expense.getSharesCents()));
    }

    /**
     * Asks for an amount until it is more than $0.00.
     *
     * @return the amount in cents
     */
    private long readPositiveAmount() {
        while (true) {
            long cents = input.readAmount("Amount: $");
            if (cents > 0) {
                return cents;
            }
            ConsoleMessages.printError("Amount must be more than $0.00.");
        }
    }

    /**
     * Lists the members numbered from 1 and asks who paid.
     *
     * @return the chosen member
     */
    private Member readPayer() {
        List<Member> members = group.getMembers();
        ConsoleMessages.printInfo("Who paid?");
        for (int i = 0; i < members.size(); i++) {
            ConsoleMessages.printOption(i + 1, members.get(i).getName());
        }
        int choice = input.readInt("Payer: ", 1, members.size());
        // The menu numbers members from 1, but the list index starts at 0.
        return members.get(choice - 1);
    }

    /**
     * Formats shares as "Alice $33.34, Bob $33.33, Carol $33.33".
     *
     * @param sharesCents each member's share in cents
     * @return the shares as one line of text
     */
    private String describeShares(Map<Member, Long> sharesCents) {
        // Lambda: turn each (member, share) pair into "Name $x.xx", then join with ", "
        return sharesCents.entrySet().stream()
                .map(e -> e.getKey().getName() + " " + MoneyFormatter.format(e.getValue()))
                .collect(Collectors.joining(", "));
        /* Classic equivalent:
        StringBuilder result = new StringBuilder();
        for (Map.Entry<Member, Long> e : sharesCents.entrySet()) {
            if (result.length() > 0) {
                result.append(", ");
            }
            result.append(e.getKey().getName()).append(" ").append(MoneyFormatter.format(e.getValue()));
        }
        return result.toString();
        */
    }

    /**
     * Prints all expenses as a numbered table: description, payer, amount and split type,
     * followed by the total spent.
     */
    private void viewExpenses() {
        List<Expense> expenses = group.getExpenses();
        if (expenses.isEmpty()) {
            ConsoleMessages.printWarning("No expenses yet. Add one with option 1.");
            return;
        }
        printExpenseTable(expenses);
    }

    /**
     * Prints expenses as a numbered box table, followed by the total spent.
     * Shared by View expenses and Edit or delete expense.
     *
     * @param expenses the expenses to print; not empty
     */
    private void printExpenseTable(List<Expense> expenses) {
        // BoxTable sizes each column to its longest cell, so the borders line up.
        BoxTable table = new BoxTable("#", "DESCRIPTION", "PAID BY", "AMOUNT", "SPLIT")
                .align(0, BoxTable.Align.CENTER)
                .align(3, BoxTable.Align.RIGHT);    // Right-aligned, so the decimal points line up.
        for (int i = 0; i < expenses.size(); i++) {
            Expense e = expenses.get(i);
            // The table numbers expenses from 1, but the list index starts at 0.
            table.addRow(String.valueOf(i + 1), e.getDescription(), e.getPayer().getName(),
                    MoneyFormatter.format(e.getAmountCents()), e.getSplitStrategy().getLabel());
        }

        Screen.printHeader(group.getName(), "Expenses");
        Screen.printTable(table);
        Screen.printSummaryLine("Total spent", MoneyFormatter.format(totalCents(expenses)));
    }

    /**
     * Adds up the amounts of a list of expenses.
     *
     * @param expenses the expenses to add up
     * @return the total in cents; 0 for an empty list
     */
    private long totalCents(List<Expense> expenses) {
        long total = 0;
        for (Expense e : expenses) {
            total += e.getAmountCents();
        }
        return total;
    }

    /**
     * Prints each member's net balance: positive = is owed money, negative = owes money.
     * Balances are already up to date: the service recalculates them after every change.
     */
    private void viewBalances() {
        if (group.getExpenses().isEmpty()) {
            ConsoleMessages.printWarning("No expenses yet, so everyone is settled.");
            return;
        }
        BoxTable table = new BoxTable("MEMBER", "NET BALANCE", "STATUS")
                .align(1, BoxTable.Align.RIGHT);    // Right-aligned, so the decimal points line up.
        for (Member m : group.getMembers()) {
            long cents = m.getBalanceCents();
            table.addRow(m.getName(), signedAmount(cents), describeBalance(cents));
        }

        Screen.printHeader(group.getName(), "Balances");
        Screen.printSummaryLine("TOTAL GROUP EXPENSES", MoneyFormatter.format(totalCents(group.getExpenses())));
        Screen.printSection("Net balance");
        Screen.printTable(table);
    }

    /**
     * Formats a balance with an explicit sign, for example "+$7.50", "-$32.50" or "$0.00".
     * {@link MoneyFormatter#format(long)} already adds the minus; this adds the plus.
     *
     * @param cents the balance in cents
     * @return the formatted balance
     */
    private String signedAmount(long cents) {
        String amount = MoneyFormatter.format(cents);
        return cents > 0 ? "+" + amount : amount;
    }

    /**
     * Explains a balance in words, so the sign doesn't have to be decoded.
     *
     * @param cents the balance in cents
     * @return "is owed", "owes" or "settled"
     */
    private String describeBalance(long cents) {
        if (cents > 0) {
            return "is owed";
        }
        if (cents < 0) {
            return "owes";
        }
        return "settled";
    }

    /**
     * Prints the settlement report: the fewest payments that bring every balance to $0.
     * This only suggests payments; balances are not changed.
     */
    private void settleUp() {
        if (group.getExpenses().isEmpty()) {
            ConsoleMessages.printWarning("No expenses yet, so everyone is settled.");
            return;
        }
        List<Settlement> settlements = settlementService.settle(group);
        Screen.printHeader(group.getName(), "Settle up");
        if (settlements.isEmpty()) {
            ConsoleMessages.printSuccess("Everyone is already settled. No payments needed.");
            return;
        }
        Screen.printSection("Suggested settlements");
        for (Settlement s : settlements) {
            // Record getters have no "get" prefix: from(), to(), amountCents().
            Screen.printSummaryLine(s.from().getName() + " pays " + s.to().getName(),
                    MoneyFormatter.format(s.amountCents()));
        }
        int count = settlements.size();
        ConsoleMessages.printInfo();
        ConsoleMessages.printInfo(count + (count == 1 ? " payment settles" : " payments settle") + " all balances.");
    }
}
