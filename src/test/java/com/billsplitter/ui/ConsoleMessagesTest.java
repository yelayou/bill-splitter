package com.billsplitter.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link ConsoleMessages}: the static methods that print to the console.
 */
class ConsoleMessagesTest {

    @Test
    void infoReturnsMessageUnchanged() {
        assertEquals("Hello, world!", ConsoleMessages.info("Hello, world!"));
    }

    @Test
    void successWrapsMessageInGreen() {
        assertEquals("\u001B[32mSuccess!\u001B[0m", ConsoleMessages.success("Success!"));
    }

    @Test
    void errorWrapsMessageInRed() {
        assertEquals("\u001B[31mError!\u001B[0m", ConsoleMessages.error("Error!"));
    }

    @Test
    void warningWrapsMessageInYellow() {
        assertEquals("\u001B[33mWarning!\u001B[0m", ConsoleMessages.warning("Warning!"));
    }
}
