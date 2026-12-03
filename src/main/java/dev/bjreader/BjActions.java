package dev.bjreader;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.decoration.ItemFrame;

/** Shared actions used by both the /bj commands and the menu. Each returns a message to show. */
public final class BjActions {
    private BjActions() {}

    public static final String[] CORNERS = {"Top left", "Top right", "Bottom left", "Bottom right"};

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    /** Fingerprint of the map you're looking at, or an error message starting with "!" */
    private static String target() {
        ItemFrame frame = HandScanner.lookedAt(mc());
        if (frame == null) return "!Look straight at a card first.";
        String fp = CardReader.fingerprint(frame.getItem(), mc().level);
        if (fp == null) return "!That card's picture hasn't loaded yet - try again in a second.";
        return fp;
    }

    public static String learn(String input) {
        String rank = Ranks.normalize(input);
        if (rank == null) return "Use A, 2-10, J, Q or K.";
        String fp = target();
        if (fp.startsWith("!")) return fp.substring(1);
        CardDatabase.learn(fp, rank);
        refresh();
        return "Got it - that card is " + rank + ".";
    }

    public static String ignore() {
        String fp = target();
        if (fp.startsWith("!")) return fp.substring(1);
        CardDatabase.learn(fp, Ranks.IGNORE);
        refresh();
        return "OK - that map isn't a card, it won't be counted.";
    }

    public static String forget() {
        String fp = target();
        if (fp.startsWith("!")) return fp.substring(1);
        boolean removed = CardDatabase.forget(fp);
        refresh();
        return removed ? "Forgot that card." : "That card wasn't taught.";
    }

    public static String what() {
        ItemFrame frame = HandScanner.lookedAt(mc());
        String rank = frame == null ? null : CardReader.identify(frame.getItem(), mc().level);
        return describe(rank, frame != null);
    }

    public static String describe(String rank, boolean lookingAtMap) {
        if (!lookingAtMap) return "Not looking at a card";
        if (rank == null) return "Unknown card - teach it";
        if (Ranks.IGNORE.equals(rank)) return "Ignored (not a card)";
        return rank + " (worth " + (rank.equals("A") ? "1 or 11" : Ranks.value(rank)) + ")";
    }

    public static String setRadius(double blocks) {
        blocks = Math.max(1, Math.min(32, blocks));
        CardDatabase.config().radius = blocks;
        CardDatabase.save();
        refresh();
        return "Maps within " + blocks + " blocks are counted.";
    }

    public static String toggleHud() {
        CardDatabase.config().hudEnabled = !CardDatabase.config().hudEnabled;
        CardDatabase.save();
        return "On-screen box " + (CardDatabase.config().hudEnabled ? "on" : "off") + ".";
    }

    public static String cycleCorner() {
        CardDatabase.config().corner = (CardDatabase.config().corner + 1) % CORNERS.length;
        CardDatabase.save();
        return "Box moved to " + CORNERS[CardDatabase.config().corner].toLowerCase() + ".";
    }

    public static String resetAll() {
        CardDatabase.config().cards.clear();
        CardDatabase.save();
        refresh();
        return "Forgot every taught card.";
    }

    private static void refresh() {
        if (mc().player != null && mc().level != null) BlackjackReader.table = HandScanner.scan(mc());
    }
}
