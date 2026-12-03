package dev.bjreader;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Card helpers. This blackjack game only has 3, 4, 5, 6, 7, 8, 9, 10 and an
 * ace worth 1 or 11. The ace is stored as "A" and shown as "1/11".
 */
public final class Ranks {
    private Ranks() {}

    /** Stored for maps that aren't cards (signs, pictures, card backs). */
    public static final String IGNORE = "IGNORE";

    /** Every card in the game, in menu order. */
    public static final String[] ALL = {"A", "3", "4", "5", "6", "7", "8", "9", "10"};

    private static final String[][] WORDS = {
            {"ACE", "A"}, {"TEN", "10"}, {"NINE", "9"}, {"EIGHT", "8"}, {"SEVEN", "7"},
            {"SIX", "6"}, {"FIVE", "5"}, {"FOUR", "4"}, {"THREE", "3"}
    };

    // "1/11" or "11/1" means the ace
    private static final Pattern ACE = Pattern.compile("(?<![0-9])(1\\s*/\\s*11|11\\s*/\\s*1)(?![0-9])");
    // A standalone number like "7", "10", "11" or "1" (e.g. "7♥", "[10]", "Card: 11")
    private static final Pattern TOKEN = Pattern.compile("(?<![A-Z0-9])(10|11|[1-9]|A)(?![A-Z0-9])");

    /** How a card is shown on screen. */
    public static String display(String rank) {
        return "A".equals(rank) ? "1/11" : rank;
    }

    /** Normalises what the player types in /bj learn. Returns null if invalid. */
    public static String normalize(String input) {
        String s = input.trim().toUpperCase(Locale.ROOT).replace(" ", "");
        switch (s) {
            case "A", "ACE", "1", "11", "1/11", "11/1" -> { return "A"; }
        }
        for (String[] w : WORDS) if (w[0].equals(s)) return w[1];
        if (s.matches("10|[3-9]")) return s;
        return null;
    }

    /** Tries to find a card in an item name or lore line. Returns null if none found. */
    public static String parse(String text) {
        if (text == null || text.isBlank()) return null;
        String s = text.toUpperCase(Locale.ROOT);
        if (ACE.matcher(s).find()) return "A";
        for (String[] w : WORDS) {
            if (Pattern.compile("\\b" + w[0] + "\\b").matcher(s).find()) return w[1];
        }
        Matcher m = TOKEN.matcher(s);
        while (m.find()) {
            String t = m.group(1);
            if (t.equals("1") || t.equals("11") || t.equals("A")) return "A";
            if (!t.equals("2")) return t;
        }
        return null;
    }

    /** Value; the ace counts as 11 here and drops to 1 in HandState if you'd bust. */
    public static int value(String rank) {
        return switch (rank) {
            case "A" -> 11;
            case "J", "Q", "K" -> 10; // only from older taught data
            default -> Integer.parseInt(rank);
        };
    }
}
