package com.billsplitter.ui;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link BoxTable}: borders, column widths and alignment.
 */
class BoxTableTest {

    @Test
    void renderDrawsBordersAndSizesColumnsToLongestCell() {
        BoxTable table = new BoxTable("MEMBER", "BALANCE")
                .addRow("Alexandra", "$7.50");

        List<String> expected = List.of(
                "┌───────────┬─────────┐",
                "│ MEMBER    │ BALANCE │",
                "├───────────┼─────────┤",
                "│ Alexandra │ $7.50   │",
                "└───────────┴─────────┘");
        assertEquals(expected, table.render());
    }

    @Test
    void rightAndCenterAlignmentPadOnTheCorrectSide() {
        BoxTable table = new BoxTable("#", "AMOUNT")
                .align(0, BoxTable.Align.CENTER)
                .align(1, BoxTable.Align.RIGHT)
                .addRow("1", "$80.00")
                .addRow("2", "$120.00");

        List<String> lines = table.render();
        // "#" is one wide, so CENTER has nothing to pad; the amounts end at the same column.
        assertEquals("│ 1 │  $80.00 │", lines.get(3));
        assertEquals("│ 2 │ $120.00 │", lines.get(4));
    }

    @Test
    void centerPutsTheOddSpaceOnTheRight() {
        BoxTable table = new BoxTable("NO.")
                .align(0, BoxTable.Align.CENTER)
                .addRow("7")
                .addRow("12");

        List<String> lines = table.render();
        assertEquals("│  7  │", lines.get(3));
        assertEquals("│ 12  │", lines.get(4));
    }

    @Test
    void tableWithNoRowsStillHasHeaderAndBorders() {
        assertEquals(4, new BoxTable("A").render().size());
    }

    @Test
    void rejectsNoHeaders() {
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown.
        assertThrows(IllegalArgumentException.class, () -> new BoxTable());
    }

    @Test
    void rejectsRowWithWrongNumberOfCells() {
        BoxTable table = new BoxTable("MEMBER", "BALANCE");
        // Lambda: the code assertThrows runs and expects to fail.
        // Classic equivalent: a try/catch that calls fail() if no exception is thrown.
        assertThrows(IllegalArgumentException.class, () -> table.addRow("Alex"));
    }
}
