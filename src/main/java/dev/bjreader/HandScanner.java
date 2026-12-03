package dev.bjreader;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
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
     * Works out the board layout from EVERY item frame on it (empty ones, pictures
     * and cards), so the split never moves when cards change:
     *  - left half of the board = VIEWER, right half = HOST (host is always one hand)
     *  - in two-hand mode, the viewer's left column = hand 1, right column = hand 2
     * Left/right comes from the way the board faces, not where you're looking.
     */
    public static TableState scan(Minecraft client) {
        AABB box = client.player.getBoundingBox().inflate(CardDatabase.config().radius);
        List<ItemFrame> frames = client.level.getEntitiesOfClass(ItemFrame.class, box, f -> true);
        if (frames.isEmpty()) return TableState.EMPTY;

        Vec3 right = boardRight(frames, client);

        // Middle of the board, from all frames
        double middle = 0;
        for (ItemFrame f : frames) middle += side(f, right);
        middle /= frames.size();

        // Middle of the viewer's side (between its two columns), from all frames on that side
        double viewerMiddle = 0;
        int viewerFrames = 0;
        for (ItemFrame f : frames) {
            double s = side(f, right);
            if (s < middle) { viewerMiddle += s; viewerFrames++; }
        }
        viewerMiddle = viewerFrames == 0 ? middle : viewerMiddle / viewerFrames;

        boolean split = CardDatabase.config().viewerTwoHands;
        List<String> v1 = new ArrayList<>(), v2 = new ArrayList<>(), host = new ArrayList<>();
        int u1 = 0, u2 = 0, uh = 0;
        for (ItemFrame f : frames) {
            ItemStack stack = f.getItem();
            if (!stack.is(Items.FILLED_MAP)) continue;
            String rank = CardReader.identify(stack, client.level);
            if (Ranks.IGNORE.equals(rank)) continue;

            double s = side(f, right);
            int which;                       // 0 = viewer (hand 1), 1 = viewer hand 2, 2 = host
            if (s >= middle) which = 2;      // host side: always the host
            else if (split && s >= viewerMiddle) which = 1;
            else which = 0;

            if (rank == null) {
                if (which == 0) u1++; else if (which == 1) u2++; else uh++;
            } else {
                (which == 0 ? v1 : which == 1 ? v2 : host).add(rank);
            }
        }
        return new TableState(HandState.of(v1, u1), HandState.of(v2, u2), HandState.of(host, uh), split);
    }

    /** "Right" as seen by someone standing in front of the board, from the way most frames face. */
    private static Vec3 boardRight(List<ItemFrame> frames, Minecraft client) {
        Map<Direction, Integer> counts = new HashMap<>();
        for (ItemFrame f : frames) {
            Direction d = f.getDirection();
            if (d.getAxis().isHorizontal()) counts.merge(d, 1, Integer::sum);
        }
        if (counts.isEmpty()) {
            // Frames on floor/ceiling: fall back to where you're looking
            return client.player.getViewVector(1f).cross(new Vec3(0, 1, 0)).normalize();
        }
        Direction facing = counts.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
        Direction r = facing.getCounterClockWise();
        Vec3 right = new Vec3(r.getStepX(), 0, r.getStepZ());
        // Make sure "right" matches YOUR right when you face the board,
        // so the left side is always VIEWER and the right side is always HOST.
        Vec3 yourRight = client.player.getViewVector(1f).cross(new Vec3(0, 1, 0));
        if (right.dot(yourRight) < 0) right = right.scale(-1);
        return right;
    }

    private static double side(ItemFrame f, Vec3 right) {
        return f.position().dot(right);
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
