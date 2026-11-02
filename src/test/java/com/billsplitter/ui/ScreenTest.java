package com.billsplitter.ui;

import com.billsplitter.OutputCapture;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Screen}: the plain-text layout pieces (banner, breadcrumb, rule, summary line).
 */
class ScreenTest {

    @Test
    void breadcrumbStartsWithAppNameAndUpperCasesParts() {
        assertEquals("DUTCHI / WEEKEND TRIP / BALANCES", Screen.breadcrumb("Weekend trip", "Balances"));
    }

    @Test
    void breadcrumbWithNoPartsIsJustTheAppName() {
        assertEquals("DUTCHI", Screen.breadcrumb());
    }

    @Test
    void ruleIsScreenWidth() {
        assertEquals(Screen.WIDTH, Screen.rule().length());
    }

    @Test
    void summaryLinePushesValueToTheRightEdge() {
        String line = Screen.summaryLine("Total expenses", "$450.00");

        assertEquals(Screen.WIDTH, line.length());
        assertTrue(line.startsWith("Total expenses "));
        assertTrue(line.endsWith(" $450.00"));
    }

    @Test
    void summaryLineKeepsOneSpaceWhenTextIsTooLong() {
        String longLabel = "x".repeat(Screen.WIDTH);
        assertEquals(longLabel + " $1.00", Screen.summaryLine(longLabel, "$1.00"));
    }

    @Test
    void bannerIsABoxWithCenteredNameAndTagline() {
        List<String> banner = Screen.banner();

        assertEquals(4, banner.size());
        // Every line is the same width, so the box edges line up.
        for (String line : banner) {
            assertEquals(Screen.WIDTH - 2, line.length());
        }
        assertTrue(banner.get(0).startsWith("╔") && banner.get(0).endsWith("╗"));
        assertTrue(banner.get(1).contains(Screen.APP_NAME));
        assertTrue(banner.get(2).contains(Screen.TAGLINE));
        assertTrue(banner.get(3).startsWith("╚") && banner.get(3).endsWith("╝"));
    }

    @Test
    void printMethodsWriteTheLayoutToTheConsole() {
        OutputCapture console = new OutputCapture();
        console.start();
        try {
            Screen.printBanner();
            Screen.printHeaderWithLabel("Home");
            Screen.printHeader("Weekend trip", "Balances");
            Screen.printSection("Net balance");
            Screen.printSummaryLine("Total expenses", "$450.00");
            Screen.printTable(new BoxTable("MEMBER").addRow("Alex"));
        } finally {
            // Always restore the real console, even if a print method throws.
            console.stop();
        }

        String printed = console.text();
        assertTrue(printed.contains("║                   DUTCHI                   ║"));
        assertTrue(printed.contains("DUTCHI                                      HOME"));
        assertTrue(printed.contains("DUTCHI / WEEKEND TRIP / BALANCES"));
        assertTrue(printed.contains("NET BALANCE"));
        assertTrue(printed.contains(Screen.summaryLine("Total expenses", "$450.00")));
        assertTrue(printed.contains("│ Alex   │"));
    }
}
