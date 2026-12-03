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
     * Splits the board by item-frame COLUMN, counted from the left as you face it:
     *   column 1 = VIEWER 1, column 2 = VIEWER 2, column 3 and every column after = HOST.
     * With two hands off, columns 1 and 2 together are one VIEWER hand.
     * Columns come from every frame on the board (empty ones and pictures too),
     * so they never move when cards change.
     */
    public static TableState scan(Minecraft client) {
        AABB box = client.player.getBoundingBox().inflate(CardDatabase.config().radius);
        List<ItemFrame> all = client.level.getEntitiesOfClass(ItemFrame.class, box, f -> true);
        if (all.isEmpty()) return TableState.EMPTY;

        Direction facing = boardFacing(all);
        Vec3 right = boardRight(facing, client);

        // Only frames on the board wall (facing the same way)
        List<ItemFrame> frames = new ArrayList<>();
        for (ItemFrame f : all) if (facing == null || f.getDirection() == facing) frames.add(f);
        if (frames.isEmpty()) return TableState.EMPTY;

        // Distinct columns, left to right
        java.util.TreeSet<Integer> columns = new java.util.TreeSet<>();
        for (ItemFrame f : frames) columns.add(column(f, right));
        List<Integer> order = new ArrayList<>(columns);

        boolean split = CardDatabase.config().viewerTwoHands;
        List<String> v1 = new ArrayList<>(), v2 = new ArrayList<>(), host = new ArrayList<>();
        int u1 = 0, u2 = 0, uh = 0;
        for (ItemFrame f : frames) {
            ItemStack stack = f.getItem();
            if (!stack.is(Items.FILLED_MAP)) continue;
            String rank = CardReader.identify(stack, client.level);
            if (Ranks.IGNORE.equals(rank)) continue;

            int col = order.indexOf(column(f, right)); // 0 = leftmost
            int which;                                  // 0 = viewer (hand 1), 1 = viewer hand 2, 2 = host
            if (col >= 2) which = 2;
            else if (col == 1 && split) which = 1;
            else which = 0;

            if (rank == null) {
                if (which == 0) u1++; else if (which == 1) u2++; else uh++;
            } else {
                (which == 0 ? v1 : which == 1 ? v2 : host).add(rank);
            }
        }
        return new TableState(HandState.of(v1, u1), HandState.of(v2, u2), HandState.of(host, uh), split);
    }

    /** Column number of a frame along the board (bigger = further right). */
    private static int column(ItemFrame f, Vec3 right) {
        net.minecraft.core.BlockPos p = f.blockPosition();
        return (int) Math.round(p.getX() * right.x + p.getZ() * right.z);
    }

    /** The way most frames face (out of the wall), or null if they're on a floor/ceiling. */
    private static Direction boardFacing(List<ItemFrame> frames) {
        Map<Direction, Integer> counts = new HashMap<>();
        for (ItemFrame f : frames) {
            Direction d = f.getDirection();
            if (d.getAxis().isHorizontal()) counts.merge(d, 1, Integer::sum);
        }
        if (counts.isEmpty()) return null;
        return counts.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
    }

    /** "Right" as seen by you when facing the board. */
    private static Vec3 boardRight(Direction facing, Minecraft client) {
        Vec3 yourRight = client.player.getViewVector(1f).cross(new Vec3(0, 1, 0));
        if (facing == null) {
            // Board on a floor/ceiling: use the axis closest to your right
            return Math.abs(yourRight.x) >= Math.abs(yourRight.z)
                    ? new Vec3(Math.signum(yourRight.x), 0, 0) : new Vec3(0, 0, Math.signum(yourRight.z));
        }
        Direction r = facing.getCounterClockWise();
        Vec3 right = new Vec3(r.getStepX(), 0, r.getStepZ());
        if (right.dot(yourRight) < 0) right = right.scale(-1);
        return right;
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
