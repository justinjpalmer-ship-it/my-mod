package dev.bjreader;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapState;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.security.MessageDigest;
import java.util.HexFormat;

/** Works out which card a map shows. */
public final class CardReader {
    private CardReader() {}

    /**
     * Order of checks:
     * 1. A card you taught with /bj learn (matched by the map's picture)
     * 2. The map's name (e.g. "King of Hearts", "K♥")
     * 3. The map's lore lines
     */
    public static String identify(ItemStack stack, World world) {
        String rank = CardDatabase.lookup(fingerprint(stack, world));
        if (rank != null) return rank;

        Text custom = stack.get(DataComponentTypes.CUSTOM_NAME);
        if (custom != null) {
            rank = Ranks.parse(custom.getString());
            if (rank != null) return rank;
        }

        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore != null) {
            for (Text line : lore.lines()) {
                rank = Ranks.parse(line.getString());
                if (rank != null) return rank;
            }
        }
        return null;
    }

    /**
     * A short fingerprint of the map's picture. The same card image always
     * gives the same fingerprint, even if the server uses a different map id.
     * Returns null if the picture hasn't loaded yet.
     */
    public static String fingerprint(ItemStack stack, World world) {
        MapState state = FilledMapItem.getMapState(stack, world);
        if (state == null || state.colors == null) return null;

        boolean hasPixels = false;
        for (byte b : state.colors) {
            if (b != 0) { hasPixels = true; break; }
        }
        if (!hasPixels) return null;

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            return HexFormat.of().formatHex(md.digest(state.colors)).substring(0, 16);
        } catch (Exception e) {
            return null;
        }
    }
}
