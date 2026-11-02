package com.billsplitter;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link BillSplitterApp#main(String[])}: the whole app, started the way
 * {@code java -jar} starts it, with {@code System.in} replaced by scripted text.
 */
class BillSplitterAppTest {

    /** Captures everything the app prints. */
    private final OutputCapture console = new OutputCapture();

    /** The real keyboard input, put back after each test. */
    private final InputStream originalIn = System.in;

    @BeforeEach
    void setUp() {
        console.start();
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        console.stop();
    }

    /**
     * Starts the app as if the user typed {@code script}.
     *
     * @param script every line the user types, each ending with "\n"
     */
    private void runApp(String script) {
        System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
        BillSplitterApp.main(new String[0]);
    }

    @Test
    void startsWithBannerAndQuitsCleanly() {
        runApp("0\n");

        String printed = console.text();
        assertTrue(printed.contains("Shared expense tracker"));
        assertTrue(printed.contains("Goodbye!"));
    }

    @Test
    void closedInputExitsWithMessageInsteadOfCrashing() {
        // No input at all, like pressing Ctrl+D at the first prompt.
        runApp("");

        assertTrue(console.text().contains("✖ Input closed. Exiting."));
    }
}
