package com.finankal.api.service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Turns BDO's "transactions.csv" export (BBAN, counter party, amount, credit/debit, book date, description)
 * into the text BankStatementParser reads for BDO's "Account Activities" PDF: a header naming the account,
 * then one "Mon d, yyyy Counterparty Description -PHP1,000.00" line per row, money out negative.
 */
public final class StatementCsvText {

    private StatementCsvText() {
    }

    public static String extract(byte[] csv) {
        String content = new String(csv, StandardCharsets.UTF_8).replace("﻿", "");
        List<List<String>> rows = new ArrayList<>();
        for (String line : content.split("\\R")) {
            if (!line.isBlank()) {
                rows.add(split(line));
            }
        }
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("The file is empty.");
        }
        List<String> header = rows.get(0).stream().map(h -> h.trim().toLowerCase(Locale.ROOT)).toList();
        int account = header.indexOf("account number(bban)");
        int counterparty = header.indexOf("counter party name");
        int amount = header.indexOf("amount");
        int direction = header.indexOf("credit/debit indicator");
        int date = header.indexOf("book date");
        int description = header.indexOf("description");
        if (account < 0 || amount < 0 || direction < 0 || date < 0) {
            throw new IllegalArgumentException("This CSV isn't a BDO transaction export.");
        }

        StringBuilder text = new StringBuilder("Exported date range\n");
        text.append("Account number: ").append(rows.size() > 1 ? cell(rows.get(1), account) : "").append("\n");
        text.append("Date Counterparty Description Amount\n");
        for (List<String> row : rows.subList(1, rows.size())) {
            String sign = cell(row, direction).equalsIgnoreCase("debit") ? "-" : "";
            String day = cell(row, date).replaceFirst("^([A-Za-z]{3}) 0(\\d,)", "$1 $2"); // "Nov 06" → "Nov 6"
            text.append(day).append(' ')
                    .append(cell(row, counterparty).replaceAll("\\s+", " ")).append(' ')
                    .append(cell(row, description).replaceAll("\\s+", " ")).append(' ')
                    .append(sign).append("PHP").append(cell(row, amount)).append('\n');
        }
        return text.toString();
    }

    private static String cell(List<String> row, int i) {
        return i >= 0 && i < row.size() ? row.get(i).trim() : "";
    }

    /** One CSV line; commas inside double quotes ("Nov 16, 2026") stay in the cell. */
    private static List<String> split(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false;
        for (char c : line.toCharArray()) {
            if (c == '"') {
                quoted = !quoted;
            } else if (c == ',' && !quoted) {
                cells.add(cell.toString());
                cell.setLength(0);
            } else {
                cell.append(c);
            }
        }
        cells.add(cell.toString());
        return cells;
    }
}
