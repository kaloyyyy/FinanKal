package com.finankal.api.service;

import com.finankal.api.service.BankStatementParser.Line;
import com.finankal.api.service.BankStatementParser.Result;

import java.math.BigDecimal;
import java.time.DateTimeException;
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
 * Maya Wallet's Transactions screen, read off screenshots (one OCR text per image, from
 * {@link StatementImageText#highContrast}). A date pill heads each day; a row is "Received money from 08:14 AM"
 * above "Name ₱327.11", with a minus sign on money out. Overlapping screenshots are merged as for
 * {@link MariScreenshotParser}. A row is recorded only when its wording and its sign agree on the direction;
 * anything else is reported in the result's skipped list.
 * shortcut: the screen shows no balance or daily row, so a stretch nobody captured goes unnoticed.
 */
final class MayaScreenshotParser {

    private static final Pattern DAY_PILL = Pattern.compile(
            "(January|February|March|April|May|June|July|August|September|October|November|December) (\\d{1,2}), ?(\\d{4})");
    // Today's rows sit under a "Today" pill and say how long ago instead of the time.
    private static final Pattern TODAY_PILL = Pattern.compile("(?i)^\\W{0,4}today\\W{0,4}$");
    // OCR can drop the space: "1min ago".
    private static final String AGO = "(?i:(?:\\d+|an?) ?(?:second|sec|minute|min|hour|hr)s? ?ago|just ?now)";
    private static final Pattern HEAD = Pattern.compile("^(.*?) ?(\\d{1,2}:\\d{2} [AP]M|" + AGO + ")$");
    // A screenshot's file name usually carries the day it was taken: "Screenshot_20261203-181200.jpg".
    private static final Pattern FILE_DATE = Pattern.compile("(?<!\\d)(20\\d{2})[-_]?(\\d{2})[-_]?(\\d{2})(?!\\d)");
    // The peso sign reads as "P", "F", "®" or nothing. Thousands must be grouped, so a sign read as a digit fails.
    private static final Pattern DETAIL = Pattern.compile(
            "^(.+?) (- ?)?(?:[^\\d\\s-] ?)?(\\d{1,3}(?:,\\d{3})*\\.\\d{2})$");
    private static final Pattern MONEY_IN = Pattern.compile("(?i)^received\\b");
    private static final Pattern MONEY_OUT = Pattern.compile("(?i)^(sent|purchased|bills payment)\\b");
    private static final DateTimeFormatter DAY = new DateTimeFormatterBuilder()
            .parseCaseInsensitive().appendPattern("MMMM d yyyy").toFormatter(Locale.ENGLISH);
    private static final DateTimeFormatter TIME = new DateTimeFormatterBuilder()
            .parseCaseInsensitive().appendPattern("h:mm a").toFormatter(Locale.ENGLISH);

    private record Key(LocalDateTime time, BigDecimal signed) {}

    /** A row scrolled above its day's pill; the note is dropped when another image has the row with its date. */
    private record Undated(LocalTime time, BigDecimal signed, String note) {}

    private MayaScreenshotParser() {
    }

    /**
     * The day a screenshot's "Today" means: the date in its file name, else the day it's imported.
     * shortcut: a screenshot with no date in its name, imported on a later day, is dated that day.
     */
    static LocalDate takenOn(String fileName, LocalDate importedOn) {
        Matcher m = FILE_DATE.matcher(fileName == null ? "" : fileName);
        if (m.find()) {
            try {
                LocalDate named = LocalDate.of(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)),
                        Integer.parseInt(m.group(3)));
                return named.isAfter(importedOn) ? importedOn : named;
            } catch (DateTimeException e) {
                return importedOn; // digits that aren't a date
            }
        }
        return importedOn;
    }

    /** takenOn holds, per image, the day its "Today" pill means. */
    static Result parse(List<String> images, List<LocalDate> takenOn) {
        Map<Key, List<Line>> rows = new HashMap<>();
        Set<String> skipped = new LinkedHashSet<>();
        List<Undated> undated = new ArrayList<>();

        int number = 0;
        for (String text : images) {
            number++;
            Map<Key, List<Line>> here = new HashMap<>();
            LocalDate day = null;
            String head = null; // the row's first line, until its second line is read
            int found = 0;
            for (String raw : text.split("\\R")) {
                String line = raw.replaceAll("\\s+", " ").trim();
                Matcher pill = DAY_PILL.matcher(line);
                if (pill.find()) {
                    try {
                        day = LocalDate.parse(pill.group(1) + " " + pill.group(2) + " " + pill.group(3), DAY);
                    } catch (DateTimeParseException e) {
                        day = null;
                        skipped.add("Unreadable date: " + pill.group());
                    }
                    head = null;
                    continue;
                }
                if (TODAY_PILL.matcher(line).matches()) {
                    day = takenOn.get(number - 1);
                    head = null;
                    continue;
                }
                if (HEAD.matcher(line).matches()) {
                    head = line;
                    continue;
                }
                Matcher detail = DETAIL.matcher(line);
                boolean amount = detail.matches();
                if (head == null) {
                    if (amount) {
                        skipped.add("Screenshot " + number + ", row cut off or unreadable: " + line);
                    }
                    continue;
                }
                Matcher top = HEAD.matcher(head);
                top.matches();
                String type = top.group(1);
                boolean in = MONEY_IN.matcher(type).find();
                boolean out = MONEY_OUT.matcher(type).find();
                String shown = (type + " " + line + " at " + top.group(2) + (day == null ? "" : " on " + day)).trim();
                head = null;
                if (!amount) {
                    // "Account Profile has been updated" has no amount and moves no money.
                    if (in || out || line.matches(".*\\d[.,]?\\d{2}$")) {
                        skipped.add("Unreadable amount: " + shown);
                    }
                    continue;
                }
                boolean minus = detail.group(2) != null;
                if (in == out || out != minus) {
                    skipped.add("Unsure whether money went in or out: " + shown);
                    continue;
                }
                LocalTime time;
                if (top.group(2).matches(AGO)) {
                    // No clock time to merge overlaps by, and "ago" differs between screenshots: one stand-in, last in the day.
                    // shortcut: the same row also captured on a later day, with its time, in one upload counts twice.
                    time = LocalTime.MAX;
                    if (day == null) {
                        day = takenOn.get(number - 1); // scrolled above the "Today" pill
                    }
                } else {
                    try {
                        time = LocalTime.parse(top.group(2), TIME);
                    } catch (DateTimeParseException e) {
                        skipped.add("Unreadable time: " + shown);
                        continue;
                    }
                }
                BigDecimal value = new BigDecimal(detail.group(3).replace(",", ""));
                BigDecimal signed = minus ? value.negate() : value;
                if (day == null) {
                    undated.add(new Undated(time, signed, "No date visible: " + shown));
                    continue;
                }
                found++;
                here.computeIfAbsent(new Key(LocalDateTime.of(day, time), signed), k -> new ArrayList<>())
                        .add(new Line(day, type + " " + detail.group(1), value, minus));
            }
            if (found == 0) {
                skipped.add("Screenshot " + number + " has no readable rows.");
            }
            here.forEach((key, seen) -> rows.merge(key, seen, (a, b) -> a.size() >= b.size() ? a : b));
        }

        for (Undated u : undated) {
            if (rows.keySet().stream().noneMatch(k -> k.time().toLocalTime().equals(u.time()) && k.signed().equals(u.signed()))) {
                skipped.add(u.note());
            }
        }

        List<Line> lines = rows.entrySet().stream()
                .sorted(Comparator.comparing((Map.Entry<Key, List<Line>> e) -> e.getKey().time())
                        .thenComparing(e -> e.getKey().signed()))
                .flatMap(e -> e.getValue().stream())
                .toList();
        LocalDate start = lines.isEmpty() ? null : lines.get(0).date();
        LocalDate end = lines.isEmpty() ? null : lines.get(lines.size() - 1).date();
        return new Result(lines, List.copyOf(skipped), null, null, start, end);
    }
}
