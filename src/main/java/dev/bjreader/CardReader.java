package dev.bjreader;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.security.MessageDigest;
import java.util.HexFormat;

/** Works out which card a map shows. */
public final class CardReader {
    private CardReader() {}

    /**
     * 1. A card you taught (matched by the map's picture)
     * 2. The map's name (e.g. "King of Hearts", "K♥")
     * 3. The map's lore lines
     */
    public static String identify(ItemStack stack, Level level) {
        String rank = CardDatabase.lookup(fingerprint(stack, level));
        if (rank != null) return rank;

        Component custom = stack.get(DataComponents.CUSTOM_NAME);
        if (custom != null) {
            rank = Ranks.parse(custom.getString());
            if (rank != null) return rank;
        }

        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore != null) {
            for (Component line : lore.lines()) {
                rank = Ranks.parse(line.getString());
                if (rank != null) return rank;
            }
        }
        return null;
    }

    /** Fingerprint of the map's picture; null if it hasn't loaded yet. */
    public static String fingerprint(ItemStack stack, Level level) {
        MapItemSavedData data = MapItem.getSavedData(stack, level);
        if (data == null || data.colors == null) return null;

        boolean hasPixels = false;
        for (byte b : data.colors) {
            if (b != 0) { hasPixels = true; break; }
        }
        if (!hasPixels) return null;

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            return HexFormat.of().formatHex(md.digest(data.colors)).substring(0, 16);
        } catch (Exception e) {
            return null;
        }
    }
}
