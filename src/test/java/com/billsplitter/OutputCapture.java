package com.billsplitter;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Test helper that redirects {@code System.out} into a buffer, so a test can check what the
 * console printed.
 * <p>
 * Use it in pairs: {@link #start()} in {@code @BeforeEach} and {@link #stop()} in
 * {@code @AfterEach}, so every test starts with an empty buffer and the real console is always
 * restored, even when a test fails.
 */
public final class OutputCapture {

    /** Matches one ANSI color code, such as {@code ESC[38;2;97;255;202m} or {@code ESC[0m}. */
    private static final String ANSI_CODE = "\u001B\\[[0-9;]*m";

    /** The real console, put back by {@link #stop()}. */
    private final PrintStream original = System.out;

    /** Everything printed while capturing. */
    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    /**
     * Starts capturing: from now on, {@code System.out} writes into the buffer.
     * UTF-8 so box-drawing characters and icons (─, ✔) come back unchanged.
     */
    public void start() {
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    /**
     * Stops capturing and restores the real console.
     */
    public void stop() {
        System.setOut(original);
    }

    /**
     * Returns everything printed so far, with the color codes removed,
     * so assertions can match the text the user reads.
     *
     * @return the printed text without ANSI codes
     */
    public String text() {
        return buffer.toString(StandardCharsets.UTF_8).replaceAll(ANSI_CODE, "");
    }
}
