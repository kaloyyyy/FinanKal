package com.finankal.api.service;

import com.finankal.api.service.BankStatementParser.Line;
import com.finankal.api.service.BankStatementParser.Result;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MariScreenshotParserTest {

    private static final String HEADER = """
            12:44 & wll Goa
            < Transaction History EA
            MariBank ShopeePay
            Last 30 days Vv All Types ¥
            Show Interest
            """;

    /** Tesseract's output for two overlapping screenshots, names invented. */
    @Test
    void mergesOverlapAndReportsWhatItDoesNotImport() {
        String newer = HEADER + """
                Juan Dela Cruz
                $ Transfer -PHP 1.00
                08 Nov 2026, 05:55
                Juan Dela Cruz
                $s Transfer -PHP 1.00
                08 Nov 2026, 05:55
                Juan Dela Cruz
                Cc -PHP 1.00
                Transfer
                08 Nov 2026, 05:54 RetunKiod
                Juan Dela Cruz
                Cc -PHP 2.00
                Transfer
                08 Nov 2026, 05:53
                Savings Interest
                é. Interest +PHP 0.06
                08 Nov 2026, 01:26
                Savings Interest
                é. Interest +PHP 0.06
                06 Nov 2026, 01:25
                Maria Santos
                frase Transfer -PHP 2,500.00
                0 O <q
                """;
        String older = HEADER + """
                Savings Interest
                é. Interest +PHP 0.06
                06 Nov 2026, 01:25
                Outgoing: PHP 11,795.56
                Oct 2026 Incoming: PHP 11,875.00
                Net Interest: PHP 3.06
                Maria Santos
                frase Transfer -PHP 2,500.00
                05 Nov 2026, 16:02
                0 O <q
                """;

        MariScreenshotParser.Accounts read = MariScreenshotParser.parse(List.of(newer, older));
        Result r = read.savings();
        assertTrue(read.card().lines().isEmpty());

        assertEquals(List.of(
                new Line(LocalDate.of(2026, 11, 5), "Maria Santos (Transfer)", new BigDecimal("2500.00"), true),
                new Line(LocalDate.of(2026, 11, 6), "Savings Interest (Interest)", new BigDecimal("0.06"), false),
                new Line(LocalDate.of(2026, 11, 8), "Savings Interest (Interest)", new BigDecimal("0.06"), false),
                new Line(LocalDate.of(2026, 11, 8), "Juan Dela Cruz (Transfer)", new BigDecimal("1.00"), true),
                new Line(LocalDate.of(2026, 11, 8), "Juan Dela Cruz (Transfer)", new BigDecimal("1.00"), true)),
                r.lines());
        assertEquals(List.of(
                "Has a status such as Refunded, not imported: Juan Dela Cruz -PHP 1.00 on 08 Nov 2026, 05:54",
                "Has a status such as Refunded, not imported: Juan Dela Cruz -PHP 2.00 on 08 Nov 2026, 05:53",
                "Screenshots may be missing rows: no Savings Interest on 7 Nov."),
                r.skipped());
        assertEquals(LocalDate.of(2026, 11, 5), r.periodStart());
        assertEquals(LocalDate.of(2026, 11, 8), r.periodEnd());
    }

    /** Tesseract's output for the December 2026 layout, which loses the orange "MariBank"; names invented. */
    @Test
    void readsTheNewLayoutAndKeepsCardPurchasesApart() {
        String text = """
                < Transaction History Q F
                Show interests

                10 Dec 2026, 01:45
                SOME-AIRLINE-FLIGHT PHP 1234567

                cas MariCard Credit : , °
                09 Dec 2026, 21:48 MYR OST 28
                SOME SHOP INC
                Gs MariCard Credit -PHP 1,250.50
                06 Dec 2026, 21:55
                Juan Dela Cruz
                S transfer -PHP 3,000.00
                06 Dec 2026, 20:49
                Credit Card Repayment INTERNAL
                Gas MariCard Credit
                PHP 8,765.43
                06 Dec 2026, 20:48
                Savings Interest

                |} Interest +PHP 0.07
                06 Dec 2026, 01:51
                """;

        assertTrue(MariScreenshotParser.isHistory(text));
        // Two images showing the same rows: each still counts once, on its own account.
        MariScreenshotParser.Accounts read = MariScreenshotParser.parse(List.of(text, text));
        Result r = read.savings();

        LocalDate day = LocalDate.of(2026, 12, 6);
        assertEquals(List.of(
                new Line(day, "Savings Interest (Interest)", new BigDecimal("0.07"), false),
                new Line(day, "Credit Card Repayment (MariCard Credit)", new BigDecimal("8765.43"), true),
                new Line(day, "Juan Dela Cruz (Transfer)", new BigDecimal("3000.00"), true)),
                r.lines());
        assertEquals(List.of(
                "Card purchase with a status, a foreign amount or an unreadable amount, not imported: "
                        + "SOME-AIRLINE-FLIGHT PHP 1234567 on 09 Dec 2026, 21:48",
                "Cut off or unreadable row on 10 Dec 2026, 01:45"),
                r.skipped());
        assertEquals(List.of(new Line(day, "SOME SHOP INC (Credit Card Transaction)", new BigDecimal("1250.50"), true)),
                read.card().lines());
        assertEquals(day, read.card().periodStart());
    }

    @Test
    void readsAFilteredListWithNoShowInterestsLine() {
        String text = """
                Transaction History
                All Success Processing Refunded
                Juan Dela Cruz
                Transfer -PHP 8,000.00
                14 Dec 2026, 14:16
                """;

        assertTrue(MariScreenshotParser.isHistory(text));
        assertEquals(1, MariScreenshotParser.parse(List.of(text)).savings().lines().size());
    }
}
