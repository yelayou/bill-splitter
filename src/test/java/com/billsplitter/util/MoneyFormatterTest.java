package com.billsplitter.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link MoneyFormatter}: cents to text and text to cents.
 */
class MoneyFormatterTest {

    @Test
    void formatShowsDollarsAndTwoDecimals() {
        assertEquals("$12.50", MoneyFormatter.format(1250));
        assertEquals("$0.07", MoneyFormatter.format(7));
        assertEquals("$0.00", MoneyFormatter.format(0));
    }

    @Test
    void formatAddsThousandsSeparatorAndMinusSign() {
        assertEquals("$1,234.56", MoneyFormatter.format(123456));
        assertEquals("-$5.00", MoneyFormatter.format(-500));
    }

    @Test
    void parseAcceptsWholeAndDecimalAmounts() {
        assertEquals(1200, MoneyFormatter.parse("12"));
        assertEquals(1250, MoneyFormatter.parse("12.5"));
        assertEquals(1205, MoneyFormatter.parse("12.05"));
        assertEquals(99, MoneyFormatter.parse("0.99"));
    }

    @Test
    void parseIgnoresDollarSignAndSpaces() {
        assertEquals(700, MoneyFormatter.parse(" $7 "));
    }

    @Test
    void isValidRejectsBadInput() {
        assertTrue(MoneyFormatter.isValid("12.50"));
        assertFalse(MoneyFormatter.isValid("abc"));
        assertFalse(MoneyFormatter.isValid("-5"));
        assertFalse(MoneyFormatter.isValid("12.345"));
        assertFalse(MoneyFormatter.isValid("12."));
        assertFalse(MoneyFormatter.isValid(""));
        assertFalse(MoneyFormatter.isValid(null));
    }

    @Test
    void parseThrowsOnInvalidText() {
        assertThrows(IllegalArgumentException.class, () -> MoneyFormatter.parse("abc"));
        /* Classic equivalent of the lambda above:
        try {
            MoneyFormatter.parse("abc");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // test passes
        }
        */
    }
}
