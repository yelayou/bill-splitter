package com.billsplitter;

import com.billsplitter.service.ExpenseService;
import com.billsplitter.service.GroupService;
import com.billsplitter.service.SettlementService;
import com.billsplitter.ui.ConsoleInput;
import com.billsplitter.ui.MainMenu;

import java.util.Scanner;

/**
 * Entry point of the Bill Splitter console application.
 */
public class BillSplitterApp {

    /**
     * Starts the application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("=== Bill Splitter ===");
        // One Scanner for the whole app: several Scanners on System.in can lose input.
        // try-with-resources closes it automatically when the app ends.
        try (Scanner scanner = new Scanner(System.in)) {
            // Build the objects here and pass them in ("wiring"); the menus never create their own.
            MainMenu mainMenu = new MainMenu(new ConsoleInput(scanner), new GroupService(),
                    new ExpenseService(), new SettlementService());
            mainMenu.run();
        } catch (IllegalStateException e) {
            // Input stream closed (for example Ctrl+D): exit cleanly instead of showing a stack trace.
            System.out.println();
            System.out.println(e.getMessage() + " Exiting.");
        }
    }
}
