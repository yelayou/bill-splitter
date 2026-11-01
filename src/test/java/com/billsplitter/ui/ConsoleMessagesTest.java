package com.billsplitter.ui;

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
}
