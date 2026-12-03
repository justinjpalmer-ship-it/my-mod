package dev.bjreader;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class HandScanner {
    private HandScanner() {}

    /** Item frames holding a map within the given distance of the player. */
    public static List<ItemFrameEntity> mapFrames(MinecraftClient client, double radius) {
        ClientPlayerEntity player = client.player;
        Box box = player.getBoundingBox().expand(radius);
        return client.world.getEntitiesByClass(ItemFrameEntity.class, box,
                f -> f.getHeldItemStack().isOf(Items.FILLED_MAP));
    }

    /**
     * Reads every card near you and splits them into the left half of the
     * board (VIEWER) and the right half (HOST), as seen from where you face.
     * The split line is the middle of all the maps on the board (the lever
     * column), so it still works if you stand a bit off-centre.
     */
    public static TableState scan(MinecraftClient client) {
        List<ItemFrameEntity> frames = mapFrames(client, CardDatabase.config().radius);
        if (frames.isEmpty()) return TableState.EMPTY;

        Vec3d eye = client.player.getEyePos();
        Vec3d look = client.player.getRotationVec(1f);
        Vec3d right = look.crossProduct(new Vec3d(0, 1, 0)).normalize();

        // Middle of the board = average sideways position of every map (headers included, they're symmetric)
        double middle = 0;
        for (ItemFrameEntity f : frames) middle += side(f, eye, right);
        middle /= frames.size();
        final double mid = middle;

        List<ItemFrameEntity> sorted = new ArrayList<>(frames);
        sorted.sort(Comparator.comparingDouble(f -> side(f, eye, right)));

        List<String> viewerRanks = new ArrayList<>(), hostRanks = new ArrayList<>();
        int viewerUnknown = 0, hostUnknown = 0;
        for (ItemFrameEntity frame : sorted) {
            String rank = CardReader.identify(frame.getHeldItemStack(), client.world);
            if (Ranks.IGNORE.equals(rank)) continue;
            boolean isViewer = side(frame, eye, right) < mid;
            if (rank == null) {
                if (isViewer) viewerUnknown++; else hostUnknown++;
            } else {
                (isViewer ? viewerRanks : hostRanks).add(rank);
            }
        }
        return new TableState(HandState.of(viewerRanks, viewerUnknown), HandState.of(hostRanks, hostUnknown));
    }

    private static double side(ItemFrameEntity f, Vec3d eye, Vec3d right) {
        return f.getPos().subtract(eye).dotProduct(right);
    }

    /** The map you're looking at (aimed within ~14 degrees), or null. */
    public static ItemFrameEntity lookedAt(MinecraftClient client) {
        if (client.player == null || client.world == null) return null;
        Vec3d eye = client.player.getEyePos();
        Vec3d look = client.player.getRotationVec(1f);

        ItemFrameEntity best = null;
        double bestDot = 0.97;
        for (ItemFrameEntity f : mapFrames(client, Math.max(8, CardDatabase.config().radius))) {
            Vec3d to = f.getPos().subtract(eye).normalize();
            double dot = look.dotProduct(to);
            if (dot > bestDot) {
                bestDot = dot;
                best = f;
            }
        }
        return best;
    }
}
