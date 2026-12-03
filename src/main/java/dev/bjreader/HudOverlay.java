package dev.bjreader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The small box on your screen: just the VIEWER and HOST totals. Drag it around from the menu. */
public final class HudOverlay {
    private HudOverlay() {}

    static final int PAD = 4, LINE_H = 10;

    public static void render(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !CardDatabase.config().hudEnabled) return;
        if (mc.gui.screen() instanceof BjScreen || mc.gui.screen() instanceof MoveHudScreen) return;
        draw(graphics, CardDatabase.config().hudX, CardDatabase.config().hudY);
    }

    private static String[] lines() {
        TableState t = BlackjackReader.table;
        if (CardDatabase.config().viewerTwoHands) {
            return new String[]{"VIEWER 1: " + amount(t.viewer()), "VIEWER 2: " + amount(t.viewer2()), "HOST: " + amount(t.host())};
        }
        return new String[]{"VIEWER: " + amount(t.viewer()), "HOST: " + amount(t.host())};
    }

    private static int[] colors() {
        TableState t = BlackjackReader.table;
        if (CardDatabase.config().viewerTwoHands) {
            return new int[]{color(t.viewer()), color(t.viewer2()), color(t.host())};
        }
        return new int[]{color(t.viewer()), color(t.host())};
    }

    public static int width() {
        Minecraft mc = Minecraft.getInstance();
        int w = 0;
        for (String l : lines()) w = Math.max(w, mc.font.width(l));
        return Math.max(w, mc.font.width("VIEWER 1: 00")) + PAD * 2;
    }

    public static int height() {
        return lines().length * LINE_H + PAD * 2 - 2;
    }

    /** Draws the box with its top-left corner at (x, y), kept on screen. */
    public static void draw(GuiGraphicsExtractor graphics, double xPos, double yPos) {
        Minecraft mc = Minecraft.getInstance();
        int w = width(), h = height();
        int x = (int) Math.max(0, Math.min(graphics.guiWidth() - w, xPos));
        int y = (int) Math.max(0, Math.min(graphics.guiHeight() - h, yPos));

        graphics.fill(x, y, x + w, y + h, 0xA0000000);
        String[] lines = lines();
        int[] colors = colors();
        for (int i = 0; i < lines.length; i++) {
            graphics.text(mc.font, lines[i], x + PAD, y + PAD + i * LINE_H, colors[i], true);
        }
    }

    private static String amount(HandState h) {
        if (h.ranks().isEmpty()) return "-";
        return String.valueOf(h.total());
    }

    private static int color(HandState h) {
        if (h.ranks().isEmpty()) return 0xFF888888;
        if (h.total() > 21) return 0xFFFF5555;
        if (h.total() == 21) return 0xFF55FF55;
        return 0xFFFFFFFF;
    }
}
