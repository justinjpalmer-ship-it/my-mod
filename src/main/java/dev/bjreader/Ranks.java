package dev.bjreader;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Card rank helpers. Ranks are stored as "A", "2".."10", "J", "Q", "K". */
public final class Ranks {
    private Ranks() {}

    /** Stored for maps that aren't cards (signs, pictures, card backs). */
    public static final String IGNORE = "IGNORE";

    private static final String[][] WORDS = {
            {"ACE", "A"}, {"KING", "K"}, {"QUEEN", "Q"}, {"JACK", "J"},
            {"TEN", "10"}, {"NINE", "9"}, {"EIGHT", "8"}, {"SEVEN", "7"}, {"SIX", "6"},
            {"FIVE", "5"}, {"FOUR", "4"}, {"THREE", "3"}, {"TWO", "2"}
    };

    // A standalone rank token like "K", "10", "7" (e.g. "K♥", "10 of Spades", "[7]")
    private static final Pattern TOKEN = Pattern.compile("(?<![A-Z0-9])(10|[2-9]|[AJQK])(?![A-Z0-9])");

    /** Normalises what the player types in /bj learn. Returns null if invalid. */
    public static String normalize(String input) {
        String s = input.trim().toUpperCase(Locale.ROOT);
        switch (s) {
            case "A", "ACE", "1", "11" -> { return "A"; }
            case "K", "KING" -> { return "K"; }
            case "Q", "QUEEN" -> { return "Q"; }
            case "J", "JACK" -> { return "J"; }
            case "T", "10", "TEN" -> { return "10"; }
        }
        for (String[] w : WORDS) if (w[0].equals(s)) return w[1];
        if (s.matches("[2-9]")) return s;
        return null;
    }

    /** Tries to find a card rank in an item name or lore line. Returns null if none found. */
    public static String parse(String text) {
        if (text == null || text.isBlank()) return null;
        String s = text.toUpperCase(Locale.ROOT);
        for (String[] w : WORDS) {
            if (Pattern.compile("\\b" + w[0] + "\\b").matcher(s).find()) return w[1];
        }
        Matcher m = TOKEN.matcher(s);
        return m.find() ? m.group(1) : null;
    }

    /** Blackjack value; aces count as 11 here and are reduced in HandState. */
    public static int value(String rank) {
        return switch (rank) {
            case "A" -> 11;
            case "J", "Q", "K" -> 10;
            default -> Integer.parseInt(rank);
        };
    }
}
