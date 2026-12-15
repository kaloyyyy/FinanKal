package com.finankal.api.service;

import com.finankal.api.service.BankStatementParser.Line;
import com.finankal.api.service.BankStatementParser.Result;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MariBank's in-app Transaction History, read off screenshots (one OCR text per image). A row is a name,
 * then its type and signed amount, then "02 Nov 2026, 01:24". Screenshots of one scroll overlap, so a row
 * (same time and amount) counts as often as in the image that shows it most. The list also shows what the
 * MariBank credit card bought; that isn't savings money, so it's returned apart. Anything unclear is reported
 * in the skipped list, never guessed.
 */
final class MariScreenshotParser {

    private static final Pattern DATE = Pattern.compile("(\\d{1,2} [A-Za-z]{3} \\d{4}), ?(\\d{1,2}:\\d{2})(.*)$");
    // Thousands must be grouped, so a misread digit fails instead of changing the amount.
    private static final Pattern AMOUNT = Pattern.compile("([-+—–])? ?PHP ?(\\d{1,3}(?:,\\d{3})*\\.\\d{2})(?!\\d)");
    private static final Pattern MONTH_TOTALS = Pattern.compile("(?i)\\b(outgoing|incoming|net interest):");
    // OCR puts scraps of the row's icon before the type ("frase Transfer"), so known types are picked out.
    private static final Pattern TYPE = Pattern.compile(
            "(?i)(loan disbursement|loan repayment|load - .+|mar\\s?i\\s?card credit|transfer|payment|interest|reward)$");
    // The account's name is orange and often isn't read, so the interest checkbox identifies the screen too.
    private static final Pattern SHOW_INTEREST = Pattern.compile("(?i)show interest");
    // OCR sometimes splits the word ("Mar iCard Credit").
    private static final Pattern CARD = Pattern.compile("(?i)\\bmar\\s?i\\s?card credit\\b");
    private static final Pattern CARD_REPAYMENT = Pattern.compile("(?i)credit card (bill )?repayment");
    // A tag on moves between the user's own MariBank accounts; their amounts have no sign.
    private static final Pattern INTERNAL = Pattern.compile(" ?\\bINTERNAL$");
    private static final DateTimeFormatter DAY = new DateTimeFormatterBuilder()
            .parseCaseInsensitive().appendPattern("d MMM yyyy").toFormatter(Locale.ENGLISH);
    private static final DateTimeFormatter SHORT_DAY = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    private record Key(LocalDateTime time, BigDecimal signed, boolean card) {}

    /** The savings account's rows and the credit card's; either may have none. What wasn't imported is listed on savings. */
    record Accounts(Result savings, Result card) {}

    /** A row that wasn't read whole; the note is dropped when another image has the row. */
    private record Partial(LocalDateTime time, String name, BigDecimal signed, String note) {}

    private MariScreenshotParser() {
    }

    /** True when the text is from MariBank's Transaction History screen. */
    private static final Pattern ROW_DATE = Pattern.compile("\\d{1,2} [A-Z][a-z]{2} \\d{4}, \\d{1,2}:\\d{2}");

    static boolean isHistory(String text) {
        return text.contains("Transaction History")
                // A filtered list has no "Show interests" line, so a dated row ("14 Dec 2026, 14:05") counts too.
                && (text.contains("MariBank") || SHOW_INTEREST.matcher(text).find() || ROW_DATE.matcher(text).find());
    }

    static Accounts parse(List<String> images) {
        Map<Key, List<Line>> rows = new HashMap<>();
        Map<Key, String> names = new HashMap<>();
        Set<String> skipped = new LinkedHashSet<>();
        List<Partial> partials = new ArrayList<>();

        int number = 0;
        for (String text : images) {
            number++;
            if (!isHistory(text)) {
                skipped.add("Screenshot " + number + " isn't MariBank's Transaction History.");
                continue;
            }
            Map<Key, List<Line>> here = new HashMap<>();
            List<String> block = new ArrayList<>();
            int dated = 0;
            for (String raw : text.split("\\R")) {
                String line = raw.replaceAll("\\s+", " ").trim();
                if (line.isEmpty() || MONTH_TOTALS.matcher(line).find()) {
                    continue;
                }
                if (SHOW_INTEREST.matcher(line).find() || line.contains("All Types")) {
                    block.clear(); // everything so far is the phone's status bar, the tabs and filters
                    continue;
                }
                Matcher date = DATE.matcher(line);
                if (!date.find()) {
                    block.add(line);
                    continue;
                }
                dated++;
                read(block, date, here, names, partials, skipped);
                block.clear();
            }
            // A row cut off at the bottom edge: its amount shows but its date doesn't.
            for (int i = 0; i < block.size(); i++) {
                Matcher amount = AMOUNT.matcher(block.get(i));
                if (amount.find()) {
                    String name = i > 0 ? block.get(i - 1) : "";
                    partials.add(new Partial(null, name, signed(amount),
                            "Cut off: " + (name + " " + amount.group()).trim()));
                }
            }
            if (dated == 0) {
                skipped.add("Screenshot " + number + " has no readable rows.");
            }
            here.forEach((key, found) -> rows.merge(key, found, (a, b) -> a.size() >= b.size() ? a : b));
        }

        for (Partial p : partials) {
            boolean readElsewhere = rows.keySet().stream().anyMatch(k ->
                    (p.time() == null ? p.name().equals(names.get(k)) : p.time().equals(k.time()))
                            && (p.signed() == null || p.signed().equals(k.signed())));
            if (!readElsewhere) {
                skipped.add(p.note());
            }
        }

        Result savings = result(rows, false, List.of());
        String gaps = daysWithoutInterest(savings.lines(), savings.periodStart(), savings.periodEnd());
        if (gaps != null) {
            skipped.add(gaps);
        }
        return new Accounts(result(rows, false, List.copyOf(skipped)), result(rows, true, List.of()));
    }

    /** One account's rows, oldest first. */
    private static Result result(Map<Key, List<Line>> rows, boolean card, List<String> skipped) {
        List<Line> lines = rows.entrySet().stream()
                .filter(e -> e.getKey().card() == card)
                .sorted(Comparator.comparing((Map.Entry<Key, List<Line>> e) -> e.getKey().time()))
                .flatMap(e -> e.getValue().stream())
                .toList();
        LocalDate start = lines.isEmpty() ? null : lines.get(0).date();
        LocalDate end = lines.isEmpty() ? null : lines.get(lines.size() - 1).date();
        return new Result(lines, skipped, null, null, start, end);
    }

    /** Reads the row whose lines are in block and whose date line matched. */
    private static void read(List<String> block, Matcher date, Map<Key, List<Line>> here, Map<Key, String> names,
                             List<Partial> partials, Set<String> skipped) {
        String when = date.group(1) + ", " + date.group(2);
        LocalDateTime time;
        try {
            time = LocalDateTime.of(LocalDate.parse(date.group(1), DAY),
                    LocalTime.parse(date.group(2), DateTimeFormatter.ofPattern("H:mm")));
        } catch (DateTimeParseException e) {
            skipped.add("Unreadable date: " + when);
            return;
        }
        boolean internal = block.stream().anyMatch(l -> INTERNAL.matcher(l).find());
        block.replaceAll(l -> INTERNAL.matcher(l).replaceFirst(""));
        block.removeIf(String::isEmpty);
        int at = -1;
        int cardAt = -1;
        Matcher amount = null;
        for (int i = 0; i < block.size(); i++) {
            Matcher m = AMOUNT.matcher(block.get(i));
            if (m.find()) {
                if (at >= 0) {
                    // Two amounts before one date: the first row's date wasn't read.
                    skipped.add("Unreadable row: " + block.get(at));
                }
                at = i;
                amount = m;
            }
            if (CARD.matcher(block.get(i)).find()) {
                cardAt = i;
            }
        }
        // An amount above a card row's type belongs to another row, or is raised by a status or a foreign amount.
        BigDecimal signed = amount == null || at < cardAt ? null : signed(amount);
        // A card row's amount can sit on a line of its own below the type, so its name is found from the type.
        int nameAt = (cardAt >= 0 ? cardAt : at) - 1;
        String name = nameAt >= 0 ? block.get(nameAt) : "";
        boolean repayment = CARD_REPAYMENT.matcher(name).find();
        boolean card = cardAt > 0 && !repayment;
        if (card && at < cardAt) {
            skipped.add("Card purchase with a status, a foreign amount or an unreadable amount, not imported: "
                    + String.join(" ", block.subList(0, cardAt)) + " on " + when);
            return;
        }
        // The INTERNAL tag is often misread ("a"), but a repayment's amount never carries a sign.
        if (cardAt > 0 && repayment && signed == null && at >= cardAt) {
            signed = new BigDecimal(amount.group(2).replace(",", "")).negate(); // paid from savings
        }
        // "Refunded" (and any other status) prints next to the date; the orange text reads badly, so any word counts.
        // The status can also be lost altogether; it still pushes the amount up, onto a line above the type.
        boolean raised = at >= 0 && at + 1 < block.size() && TYPE.matcher(block.get(at + 1)).find();
        if (raised || date.group(3).matches(".*[A-Za-z]{3}.*")) {
            skipped.add("Has a status such as Refunded, not imported: "
                    + (name + " " + (amount == null ? "" : amount.group())).trim() + " on " + when);
            return;
        }
        if (signed == null || name.isEmpty()) {
            partials.add(new Partial(time, name, signed, "Cut off or unreadable row on " + when));
            return;
        }
        String type = (block.get(at).substring(0, amount.start()) + " "
                + String.join(" ", block.subList(at + 1, block.size()))).trim();
        Matcher known = TYPE.matcher(type);
        if (card) {
            type = "Credit Card Transaction"; // the e-statement's wording, so labels carry over between the two
        } else if (cardAt >= 0) {
            type = "MariCard Credit";
        } else if (known.find()) {
            type = Character.toUpperCase(known.group().charAt(0)) + known.group().substring(1);
        }
        String description = type.isEmpty() ? name : name + " (" + type + ")";
        Key key = new Key(time, signed, card);
        names.put(key, name);
        here.computeIfAbsent(key, k -> new ArrayList<>())
                .add(new Line(time.toLocalDate(), description, signed.abs(), signed.signum() < 0));
    }

    /** The signed amount, or null when the sign wasn't read. */
    private static BigDecimal signed(Matcher amount) {
        if (amount.group(1) == null) {
            return null;
        }
        BigDecimal value = new BigDecimal(amount.group(2).replace(",", ""));
        return amount.group(1).equals("+") ? value : value.negate();
    }

    /**
     * Savings interest posts daily and the screen shows no balance, so a day without it suggests a missing screenshot.
     * shortcut: the first and last day aren't checked, and "Show Interest" must be ticked.
     */
    private static String daysWithoutInterest(List<Line> lines, LocalDate start, LocalDate end) {
        Set<LocalDate> paid = new LinkedHashSet<>();
        lines.stream().filter(l -> l.description().startsWith("Savings Interest")).forEach(l -> paid.add(l.date()));
        if (paid.isEmpty()) {
            return null;
        }
        List<String> missing = start.plusDays(1).datesUntil(end.isAfter(start) ? end : start.plusDays(1))
                .filter(d -> !paid.contains(d))
                .map(SHORT_DAY::format)
                .toList();
        return missing.isEmpty() ? null
                : "Screenshots may be missing rows: no Savings Interest on " + String.join(", ", missing) + ".";
    }
}
