package dev.bjreader;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class HandScanner {
    private HandScanner() {}

    /** Item frames holding a map within the given distance of the player. */
    public static List<ItemFrame> mapFrames(Minecraft client, double radius) {
        AABB box = client.player.getBoundingBox().inflate(radius);
        return client.level.getEntitiesOfClass(ItemFrame.class, box,
                f -> f.getItem().is(Items.FILLED_MAP));
    }

    /**
     * Works out the board layout from the card slots (empty frames and card maps,
     * not the ignored picture maps), then:
     *  - left half of the board = VIEWER, right half = HOST
     *  - in two-hand mode, the viewer's left column = hand 1, right column = hand 2
     */
    public static TableState scan(Minecraft client) {
        AABB box = client.player.getBoundingBox().inflate(CardDatabase.config().radius);
        List<ItemFrame> frames = client.level.getEntitiesOfClass(ItemFrame.class, box, f -> true);

        List<ItemFrame> slots = new ArrayList<>();
        Map<ItemFrame, String> cards = new HashMap<>(); // map frame -> rank (null value = unknown)
        for (ItemFrame f : frames) {
            ItemStack stack = f.getItem();
            if (stack.isEmpty()) {
                slots.add(f);
            } else if (stack.is(Items.FILLED_MAP)) {
                String rank = CardReader.identify(stack, client.level);
                if (Ranks.IGNORE.equals(rank)) continue;
                slots.add(f);
                cards.put(f, rank);
            }
        }
        if (cards.isEmpty()) return TableState.EMPTY;

        Vec3 eye = client.player.getEyePosition();
        Vec3 look = client.player.getViewVector(1f);
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();

        // Middle of the board
        double middle = 0;
        for (ItemFrame f : slots) middle += side(f, eye, right);
        middle /= slots.size();

        // Middle of the viewer's side (between its two columns)
        double viewerMiddle = 0;
        int viewerSlots = 0;
        for (ItemFrame f : slots) {
            double s = side(f, eye, right);
            if (s < middle) { viewerMiddle += s; viewerSlots++; }
        }
        viewerMiddle = viewerSlots == 0 ? middle : viewerMiddle / viewerSlots;

        boolean split = CardDatabase.config().viewerTwoHands;
        List<String> v1 = new ArrayList<>(), v2 = new ArrayList<>(), host = new ArrayList<>();
        int u1 = 0, u2 = 0, uh = 0;
        for (Map.Entry<ItemFrame, String> e : cards.entrySet()) {
            double s = side(e.getKey(), eye, right);
            String rank = e.getValue();
            int which = s >= middle ? 2 : (split && s >= viewerMiddle ? 1 : 0); // 0 viewer/hand1, 1 hand2, 2 host
            if (rank == null) {
                if (which == 0) u1++; else if (which == 1) u2++; else uh++;
            } else {
                (which == 0 ? v1 : which == 1 ? v2 : host).add(rank);
            }
        }
        return new TableState(HandState.of(v1, u1), HandState.of(v2, u2), HandState.of(host, uh), split);
    }

    private static double side(ItemFrame f, Vec3 eye, Vec3 right) {
        return f.position().subtract(eye).dot(right);
    }

    /** The map you're looking at (aimed within ~14 degrees), or null. */
    public static ItemFrame lookedAt(Minecraft client) {
        if (client.player == null || client.level == null) return null;
        Vec3 eye = client.player.getEyePosition();
        Vec3 look = client.player.getViewVector(1f);

        ItemFrame best = null;
        double bestDot = 0.97;
        for (ItemFrame f : mapFrames(client, Math.max(8, CardDatabase.config().radius))) {
            double dot = look.dot(f.position().subtract(eye).normalize());
            if (dot > bestDot) {
                bestDot = dot;
                best = f;
            }
        }
        return best;
    }
}
