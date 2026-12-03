package dev.bjreader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Settings + the cards you've taught the mod, saved in config/blackjackreader.json */
public final class CardDatabase {
    private CardDatabase() {}

    public static class Data {
        public double radius = 6.0;
        public boolean hudEnabled = true;
        /** Where the box sits on screen (top-left corner, in GUI pixels) */
        public double hudX = 4;
        public double hudY = 4;
        /** Viewer is playing two hands (split) */
        public boolean viewerTwoHands = false;
        /** map picture fingerprint -> rank */
        public Map<String, String> cards = new HashMap<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Data data = new Data();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("blackjackreader.json");
    }

    public static Data config() {
        return data;
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                Data d = GSON.fromJson(Files.readString(p), Data.class);
                if (d != null) {
                    if (d.cards == null) d.cards = new HashMap<>();
                    data = d;
                }
            }
        } catch (Exception e) {
            BlackjackReader.LOGGER.warn("Could not read blackjackreader.json, starting fresh", e);
        }
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(data));
        } catch (Exception e) {
            BlackjackReader.LOGGER.warn("Could not save blackjackreader.json", e);
        }
    }

    public static String lookup(String fingerprint) {
        return fingerprint == null ? null : data.cards.get(fingerprint);
    }

    public static void learn(String fingerprint, String rank) {
        data.cards.put(fingerprint, rank);
        save();
    }

    public static boolean forget(String fingerprint) {
        boolean removed = data.cards.remove(fingerprint) != null;
        if (removed) save();
        return removed;
    }
}
