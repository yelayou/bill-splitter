package com.billsplitter.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Builds a table with box-drawing borders, for example:
 * <pre>
 * ┌─────┬────────────┬──────────┐
 * │  #  │ PAID BY    │ AMOUNT   │
 * ├─────┼────────────┼──────────┤
 * │  1  │ Alex       │  $120.00 │
 * └─────┴────────────┴──────────┘
 * </pre>
 * Each column is as wide as its longest cell, so the borders always line up.
 * <p>
 * The table only builds plain text lines; it never prints. That keeps it easy to test with
 * {@code assertEquals}, and keeps color codes out of the cells (an invisible ANSI code would still
 * count toward the column width and break the alignment).
 */
public class BoxTable {

    /** How a column lines up its cells. */
    public enum Align {
        /** Text starts at the left edge; used for names and descriptions. */
        LEFT,
        /** Text ends at the right edge; used for amounts, so the decimal points line up. */
        RIGHT,
        /** Text sits in the middle; used for short numbers such as the row number. */
        CENTER
    }

    /** The column titles, shown in the first row. */
    private final List<String> headers;

    /** How each column lines up; all {@link Align#LEFT} until changed. */
    private final Align[] alignments;

    /** The data rows, each with one cell per column. */
    private final List<List<String>> rows = new ArrayList<>();

    /**
     * Creates an empty table with the given column titles.
     *
     * @param headers the column titles, at least one
     * @throws IllegalArgumentException if no headers are given
     */
    public BoxTable(String... headers) {
        if (headers.length == 0) {
            throw new IllegalArgumentException("A table needs at least one column.");
        }
        this.headers = List.of(headers);
        this.alignments = new Align[headers.length];
        Arrays.fill(alignments, Align.LEFT);
    }

    /**
     * Sets how one column lines up its cells (header included).
     *
     * @param column the column index, starting at 0
     * @param align  the alignment
     * @return this table, so calls can be chained
     * @throws IndexOutOfBoundsException if the column does not exist
     */
    public BoxTable align(int column, Align align) {
        alignments[column] = align;
        return this;
    }

    /**
     * Adds a data row.
     *
     * @param cells one value per column, in column order
     * @return this table, so calls can be chained
     * @throws IllegalArgumentException if the number of cells does not match the number of columns
     */
    public BoxTable addRow(String... cells) {
        if (cells.length != headers.size()) {
            throw new IllegalArgumentException("Expected " + headers.size() + " cells but got " + cells.length + ".");
        }
        rows.add(List.of(cells));
        return this;
    }

    /**
     * Builds the table as text lines: top border, header row, separator, data rows, bottom border.
     *
     * @return the lines of the table, ready to print one by one
     */
    public List<String> render() {
        int[] widths = columnWidths();
        List<String> lines = new ArrayList<>();
        lines.add(border(widths, '┌', '┬', '┐'));
        lines.add(row(headers, widths));
        lines.add(border(widths, '├', '┼', '┤'));
        for (List<String> cells : rows) {
            lines.add(row(cells, widths));
        }
        lines.add(border(widths, '└', '┴', '┘'));
        return lines;
    }

    /**
     * Works out how wide each column must be: the length of its longest cell, header included.
     *
     * @return the width of each column, in characters
     */
    private int[] columnWidths() {
        int[] widths = new int[headers.size()];
        for (int c = 0; c < widths.length; c++) {
            widths[c] = headers.get(c).length();
            for (List<String> cells : rows) {
                widths[c] = Math.max(widths[c], cells.get(c).length());
            }
        }
        return widths;
    }

    /**
     * Builds a horizontal border, such as {@code ┌─────┬─────┐}.
     * Each column gets its width plus 2 for the space on each side of the cell.
     *
     * @param widths the column widths
     * @param left   the left corner or edge character
     * @param middle the character where two columns meet
     * @param right  the right corner or edge character
     * @return the border line
     */
    private String border(int[] widths, char left, char middle, char right) {
        StringBuilder line = new StringBuilder().append(left);
        for (int c = 0; c < widths.length; c++) {
            if (c > 0) {
                line.append(middle);
            }
            line.append("─".repeat(widths[c] + 2));
        }
        return line.append(right).toString();
    }

    /**
     * Builds one row of cells, such as {@code │ Alex       │  $120.00 │}.
     *
     * @param cells  the values, one per column
     * @param widths the column widths
     * @return the row line
     */
    private String row(List<String> cells, int[] widths) {
        StringBuilder line = new StringBuilder("│");
        for (int c = 0; c < widths.length; c++) {
            line.append(' ').append(pad(cells.get(c), widths[c], alignments[c])).append(" │");
        }
        return line.toString();
    }

    /**
     * Pads text with spaces to exactly {@code width} characters.
     *
     * @param text  the cell text, no longer than {@code width}
     * @param width the column width
     * @param align where the text goes inside the column
     * @return the padded text
     */
    private String pad(String text, int width, Align align) {
        int space = width - text.length();
        return switch (align) {
            case LEFT -> text + " ".repeat(space);
            case RIGHT -> " ".repeat(space) + text;
            // Odd space: the extra one goes on the right.
            case CENTER -> " ".repeat(space / 2) + text + " ".repeat(space - space / 2);
        };
    }
}
