package com.finankal.api.service;

import com.finankal.api.service.BankStatementParser.Line;
import com.finankal.api.service.BankStatementParser.Result;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

        Result r = MariScreenshotParser.parse(List.of(newer, older));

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
}
