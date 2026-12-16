package com.finankal.api.service;

import com.finankal.api.service.BankStatementParser.Line;
import com.finankal.api.service.BankStatementParser.Result;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MayaScreenshotParserTest {

    /** Tesseract's output for two overlapping screenshots, names invented. */
    @Test
    void readsRowsUnderTheirDayAndReportsDoubtfulOnes() {
        String newer = """
                < Transactions
                ( November 23,2026 |
                Bills Payment for 01:22 PM
                Maya Personal Loan - P6,857.66
                Received money from 01:22 PM
                JUAN DELA CRUZ P 6,800.00
                Updated my account 03:09 AM
                Account Profile has been updated
                (| November 20,2026 )
                Received money from 11:14 PM
                Maria Santos 200.00
                Sent money to 11:00 PM
                Maria Santos P300.00
                Received money from 05:54 AM
                Maria Santos P3271
                """;
        String older = """
                < Transactions
                Received money from 11:14 PM
                Maria Santos P200.00
                ( November 19,2026 |
                Purchased from 09:14 AM
                Some Shop - P327.25
                """;

        LocalDate taken = LocalDate.of(2026, 11, 24);
        Result r = MayaScreenshotParser.parse(List.of(newer, older), List.of(taken, taken));

        assertEquals(List.of(
                new Line(LocalDate.of(2026, 11, 19), "Purchased from Some Shop", new BigDecimal("327.25"), true),
                new Line(LocalDate.of(2026, 11, 20), "Received money from Maria Santos", new BigDecimal("200.00"), false),
                new Line(LocalDate.of(2026, 11, 23), "Bills Payment for Maya Personal Loan", new BigDecimal("6857.66"), true),
                new Line(LocalDate.of(2026, 11, 23), "Received money from JUAN DELA CRUZ", new BigDecimal("6800.00"), false)),
                r.lines());
        assertEquals(List.of(
                "Unsure whether money went in or out: Sent money to Maria Santos P300.00 at 11:00 PM on 2026-11-20",
                "Unreadable amount: Received money from Maria Santos P3271 at 05:54 AM on 2026-11-20"),
                r.skipped());
    }

    @Test
    void datesTodaysRowsByWhenTheScreenshotWasTaken() {
        String text = """
                < Transactions
                ( Today )
                Sent money to 6 hours ago
                Maya Savings - P2,661.48
                Received money from 1min ago
                JUAN DELA CRUZ P5,474.00
                ( December 02,2026 )
                Received money from 12:01 PM
                Maria Santos P240.00
                """;
        LocalDate imported = LocalDate.of(2026, 12, 5);
        LocalDate taken = MayaScreenshotParser.takenOn("Screenshot_20261203-181200.jpg", imported);

        Result r = MayaScreenshotParser.parse(List.of(text), List.of(taken));

        assertEquals(List.of(
                new Line(LocalDate.of(2026, 12, 2), "Received money from Maria Santos", new BigDecimal("240.00"), false),
                new Line(LocalDate.of(2026, 12, 3), "Sent money to Maya Savings", new BigDecimal("2661.48"), true),
                new Line(LocalDate.of(2026, 12, 3), "Received money from JUAN DELA CRUZ", new BigDecimal("5474.00"), false)),
                r.lines());
        assertEquals(List.of(), r.skipped());
        assertEquals(imported, MayaScreenshotParser.takenOn("image.jpg", imported));
        assertTrue(BankStatementParser.movesSavings(BankStatementParser.Bank.MAYA, r.lines().get(1)));
        assertFalse(BankStatementParser.movesSavings(BankStatementParser.Bank.MAYA, r.lines().get(0)));
        assertFalse(BankStatementParser.movesSavings(BankStatementParser.Bank.MAYA, r.lines().get(2)));
    }
}
