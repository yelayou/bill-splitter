package com.billsplitter;

import com.billsplitter.service.ExpenseService;
import com.billsplitter.service.GroupService;
import com.billsplitter.service.SettlementService;
import com.billsplitter.ui.ConsoleInput;
import com.billsplitter.ui.ConsoleMessages;
import com.billsplitter.ui.MainMenu;
import com.billsplitter.ui.Screen;

import java.util.Scanner;

/**
 * Entry point of DUTCHI, the bill splitter console application.
 */
public class BillSplitterApp {

    /**
     * Starts the application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        Screen.printBanner();
        // One Scanner for the whole app: several Scanners on System.in can lose input.
        // try-with-resources closes it automatically when the app ends.
        try (Scanner scanner = new Scanner(System.in)) {
            // Build the objects here and pass them in ("wiring"); the menus never create their own.
            MainMenu mainMenu = new MainMenu(new ConsoleInput(scanner),
                    new GroupService(),
                    new ExpenseService(),
                    new SettlementService());
            // Start the main menu loop
            mainMenu.run();
        } catch (IllegalStateException e) {
            // Input stream closed, exit cleanly.
            ConsoleMessages.printInfo();
            ConsoleMessages.printError(e.getMessage() + " Exiting.");
        }
        // The try-with-resources block automatically closes the Scanner here.
    }
}
