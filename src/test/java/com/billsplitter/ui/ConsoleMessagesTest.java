package com.billsplitter.ui;

import com.billsplitter.OutputCapture;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link ConsoleMessages}: each format method wraps the text (and its icon, if any)
 * in its Aura color code and ends with the reset code.
 */
class ConsoleMessagesTest {

    @Test
    void infoReturnsMessageUnchanged() {
        assertEquals("Hello, world!", ConsoleMessages.info("Hello, world!"));
    }

    @Test
    void successWrapsIconAndMessageInMint() {
        assertEquals("\u001B[38;2;97;255;202m✔ Success!\u001B[0m", ConsoleMessages.success("Success!"));
    }

    @Test
    void errorWrapsIconAndMessageInCoral() {
        assertEquals("\u001B[38;2;255;103;103m✖ Error!\u001B[0m", ConsoleMessages.error("Error!"));
    }

    @Test
    void warningWrapsIconAndMessageInPeach() {
        assertEquals("\u001B[38;2;255;202;133m⚠ Warning!\u001B[0m", ConsoleMessages.warning("Warning!"));
    }

    @Test
    void headingWrapsMessageInBoldViolet() {
        assertEquals("\u001B[1m\u001B[38;2;162;119;255m--- Main Menu ---\u001B[0m",
                ConsoleMessages.heading("--- Main Menu ---"));
    }

    @Test
    void optionIsIndentedAndColorsOnlyTheNumberPink() {
        assertEquals("  \u001B[38;2;246;148;255m1.\u001B[0m Create group",
                ConsoleMessages.option(1, "Create group"));
    }

    @Test
    void hintWrapsMessageInGray() {
        assertEquals("\u001B[38;2;136;136;136mPress Enter to continue...\u001B[0m",
                ConsoleMessages.hint("Press Enter to continue..."));
    }

    @Test
    void printMethodsWriteEachMessageOnItsOwnLine() {
        OutputCapture console = new OutputCapture();
        console.start();
        try {
            ConsoleMessages.printSuccess("Saved");
            ConsoleMessages.printError("Bad input");
            ConsoleMessages.printWarning("Nothing to do");
            ConsoleMessages.printHeading("ACTIONS");
            ConsoleMessages.printOption(1, "Add expense");
            ConsoleMessages.printInfo("Plain text");
            ConsoleMessages.printInfo();
            ConsoleMessages.printPrompt("Enter your choice: ");
        } finally {
            // Always restore the real console, even if a print method throws.
            console.stop();
        }

        // System.lineSeparator() is "\n" on macOS/Linux and "\r\n" on Windows.
        String nl = System.lineSeparator();
        String expected = "✔ Saved" + nl + "✖ Bad input" + nl + "⚠ Nothing to do" + nl + "ACTIONS" + nl
                + "  1. Add expense" + nl + "Plain text" + nl + nl
                + "Enter your choice: ";   // A prompt has no new line, so the user types on the same line.
        assertEquals(expected, console.text());
    }
}
