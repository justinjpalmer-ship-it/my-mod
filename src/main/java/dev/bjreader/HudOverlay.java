package dev.bjreader;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class HudOverlay {
    private HudOverlay() {}

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || !CardDatabase.config().hudEnabled) return;

        TableState t = BlackjackReader.table;
        if (t.isEmpty()) return;

        int y = 6;
        y = drawHand(ctx, mc, "VIEWER", t.viewer(), y);
        y = drawHand(ctx, mc, "HOST", t.host(), y + 4);

        if (t.viewer().unknown() > 0 || t.host().unknown() > 0) {
            ctx.drawTextWithShadow(mc.textRenderer,
                    "Unknown map? Look at it: /bj learn <A,2-10,J,Q,K> or /bj ignore", 6, y + 4, 0xFFFFAA00);
        }
    }

    private static int drawHand(DrawContext ctx, MinecraftClient mc, String label, HandState h, int y) {
        StringBuilder title = new StringBuilder(label).append(": ");
        int color = 0xFFFFFFFF;
        if (h.ranks().isEmpty()) {
            title.append("-");
            color = 0xFF888888;
        } else {
            title.append(h.total());
            if (h.soft() && h.total() < 21) title.append(" (soft)");
            if (h.total() > 21) { title.append("  BUST"); color = 0xFFFF5555; }
            else if (h.total() == 21) { title.append("  21!"); color = 0xFF55FF55; }
        }
        ctx.drawTextWithShadow(mc.textRenderer, title.toString(), 6, y, color);

        String cards = "  " + (h.ranks().isEmpty() ? "no cards" : String.join(" ", h.ranks()));
        if (h.unknown() > 0) cards += "   +" + h.unknown() + " unknown";
        ctx.drawTextWithShadow(mc.textRenderer, cards, 6, y + 10, 0xFFBBBBBB);
        return y + 21;
    }
}
