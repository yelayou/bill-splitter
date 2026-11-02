package com.billsplitter.ui;

import com.billsplitter.OutputCapture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ConsoleInput}, using a Scanner over a String instead of System.in.
 */
class ConsoleInputTest {

    /** Captures the prompts and error messages, so retries can be checked. */
    private final OutputCapture console = new OutputCapture();

    @BeforeEach
    void setUp() {
        console.start();
    }

    @AfterEach
    void tearDown() {
        console.stop();
    }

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

    @Test
    void readLineTrimsSpaces() {
        assertEquals("Alex", inputFrom("   Alex  \n").readLine("Name: "));
    }

    @Test
    void readIntRetriesUntilWholeNumberInRange() {
        // "abc" is not a number, "12" is out of range, "3" is accepted.
        ConsoleInput input = inputFrom("abc\n12\n3\n");

        assertEquals(3, input.readInt("Choice: ", 1, 5));
        // One error for each rejected line.
        String error = "✖ Please enter a whole number from 1 to 5.";
        assertEquals(2, console.text().split(error, -1).length - 1);
    }

    @Test
    void readIntRejectsNumbersTooLongForAnInt() {
        // Ten digits could overflow an int, so the regex rejects them before parseInt can throw.
        ConsoleInput input = inputFrom("9999999999\n2\n");

        assertEquals(2, input.readInt("Choice: ", 0, 5));
        assertTrue(console.text().contains("✖ Please enter a whole number from 0 to 5."));
    }

    @Test
    void readNonBlankRetriesOnEmptyAndSpacesOnly() {
        ConsoleInput input = inputFrom("\n   \nWeekend trip\n");

        assertEquals("Weekend trip", input.readNonBlank("Group name: "));
        assertTrue(console.text().contains("✖ This cannot be empty."));
    }

    @Test
    void readYesNoAcceptsShortAndLongAnswersInAnyCase() {
        ConsoleInput input = inputFrom("maybe\nYES\ny\nNo\nn\n");

        assertTrue(input.readYesNo("Delete? "));    // "maybe" rejected, then "YES"
        assertTrue(input.readYesNo("Delete? "));    // "y"
        assertFalse(input.readYesNo("Delete? "));   // "No"
        assertFalse(input.readYesNo("Delete? "));   // "n"
        assertTrue(console.text().contains("✖ Please enter y or n."));
    }

    @Test
    void readAmountRetriesUntilValidAndReturnsCents() {
        ConsoleInput input = inputFrom("twelve\n12.50\n");

        assertEquals(1250, input.readAmount("Amount: $"));
        assertTrue(console.text().contains("✖")); // MoneyFormatter's reason is shown, then it asks again.
    }

    @Test
    void waitForEnterShowsTheContinuePrompt() {
        inputFrom("\n").waitForEnter();

        assertTrue(console.text().contains("Press Enter to continue..."));
    }
}
