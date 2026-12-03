package dev.bjreader;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class HandScanner {
    private HandScanner() {}

    /** Item frames holding a map within the given distance of the player. */
    public static List<ItemFrame> mapFrames(Minecraft client, double radius) {
        AABB box = client.player.getBoundingBox().inflate(radius);
        return client.level.getEntitiesOfClass(ItemFrame.class, box,
                f -> f.getItem().is(Items.FILLED_MAP));
    }

    /** Splits cards into the left half of the board (VIEWER) and the right half (HOST). */
    public static TableState scan(Minecraft client) {
        List<ItemFrame> frames = mapFrames(client, CardDatabase.config().radius);
        if (frames.isEmpty()) return TableState.EMPTY;

        Vec3 eye = client.player.getEyePosition();
        Vec3 look = client.player.getViewVector(1f);
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();

        double middle = 0;
        for (ItemFrame f : frames) middle += side(f, eye, right);
        middle /= frames.size();

        List<ItemFrame> sorted = new ArrayList<>(frames);
        sorted.sort(Comparator.comparingDouble(f -> side(f, eye, right)));

        List<String> viewerRanks = new ArrayList<>(), hostRanks = new ArrayList<>();
        int viewerUnknown = 0, hostUnknown = 0;
        for (ItemFrame frame : sorted) {
            String rank = CardReader.identify(frame.getItem(), client.level);
            if (Ranks.IGNORE.equals(rank)) continue;
            boolean isViewer = side(frame, eye, right) < middle;
            if (rank == null) {
                if (isViewer) viewerUnknown++; else hostUnknown++;
            } else {
                (isViewer ? viewerRanks : hostRanks).add(rank);
            }
        }
        return new TableState(HandState.of(viewerRanks, viewerUnknown), HandState.of(hostRanks, hostUnknown));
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
