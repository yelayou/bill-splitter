package com.billsplitter.ui;

import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ConsoleInput}, using a Scanner over a String instead of System.in.
 */
class ConsoleInputTest {

    /** Creates console input that reads the given text as if the user typed it ("\n" = Enter). */
    private ConsoleInput inputFrom(String text) {
        return new ConsoleInput(new Scanner(text));
    }

    @Test
    void waitForEnterAcceptsEmptyLine() {
        ConsoleInput input = inputFrom("\n");

        // Classic equivalent: a try that calls waitForEnter() with a catch that calls fail() if an exception is thrown.
        // try {
        //     input.waitForEnter();
        // } catch (Exception e) {
        //     fail("waitForEnter() threw an exception: " + e);
        // }
        // Lambda expression () -> input.waitForEnter() is equivalent to the method reference input::waitForEnter.
        assertDoesNotThrow(input::waitForEnter);
    }

    @Test
    void waitForEnterIgnoresTextBeforeEnter() {
        ConsoleInput input = inputFrom("Hello, world!\nGoodbye, world!\n");
        input.waitForEnter(); // Should ignore "Hello, world!" and return after the first Enter.

        assertEquals("Goodbye, world!", input.readLine("Prompt")); // Should read "Goodbye, world!" next.
    }

    @Test
    void waitForEnterThrowsIfInputClosed() {
        ConsoleInput input = inputFrom("");

        // Classic equivalent: a try/catch that calls fail() if no exception is thrown
        // (written out in full in MoneyFormatterTest.parseThrowsOnInvalidText).
        // The method reference input::waitForEnter is equivalent to () -> input.waitForEnter().
        assertThrows(IllegalStateException.class, input::waitForEnter);

    }
}
