package dev.bjreader;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** The small box on your screen. Always shows (unless turned off), so you know the mod is running. */
public final class HudOverlay {
    private HudOverlay() {}

    private record Line(String text, int color) {}

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || !CardDatabase.config().hudEnabled) return;
        if (mc.currentScreen instanceof BjScreen) return; // the menu shows everything already

        String key = BlackjackReader.menuKey.getBoundKeyLocalizedText().getString();
        List<Line> lines = new ArrayList<>();
        lines.add(new Line("Blackjack Reader  [" + key + "] menu", 0xFFFFAA00));

        TableState t = BlackjackReader.table;
        if (t.isEmpty()) {
            lines.add(new Line("No cards nearby", 0xFF888888));
        } else {
            hand(lines, "VIEWER", t.viewer());
            hand(lines, "HOST", t.host());
        }

        if (BlackjackReader.lookingAtMap) {
            lines.add(new Line("Looking at: " + BjActions.describe(BlackjackReader.lookingAt, true), 0xFF55FFFF));
        }
        if (t.viewer().unknown() > 0 || t.host().unknown() > 0) {
            lines.add(new Line("Unknown cards: look at one, press " + key, 0xFFFFAA00));
        }

        int pad = 4, lineH = 10;
        int w = 0;
        for (Line l : lines) w = Math.max(w, mc.textRenderer.getWidth(l.text()));
        w += pad * 2;
        int h = lines.size() * lineH + pad * 2 - 2;

        int corner = CardDatabase.config().corner;
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        int x = (corner % 2 == 0) ? 4 : sw - w - 4;
        int y = (corner < 2) ? 4 : sh - h - 4;

        ctx.fill(x, y, x + w, y + h, 0xA0000000);
        int ty = y + pad;
        for (Line l : lines) {
            ctx.drawTextWithShadow(mc.textRenderer, l.text(), x + pad, ty, l.color());
            ty += lineH;
        }
    }

    private static void hand(List<Line> lines, String label, HandState h) {
        StringBuilder s = new StringBuilder(label).append(": ");
        int color = 0xFFFFFFFF;
        if (h.ranks().isEmpty()) {
            s.append("-");
            color = 0xFF888888;
        } else {
            s.append(h.total());
            if (h.soft() && h.total() < 21) s.append(" soft");
            if (h.total() > 21) { s.append(" BUST"); color = 0xFFFF5555; }
            else if (h.total() == 21) { s.append(" 21!"); color = 0xFF55FF55; }
            s.append("   (").append(String.join(" ", h.ranks())).append(")");
        }
        if (h.unknown() > 0) s.append(" +").append(h.unknown()).append("?");
        lines.add(new Line(s.toString(), color));
    }
}
