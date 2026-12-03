package dev.bjreader;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** The Blackjack Reader menu (press B, or type /bj). */
public class BjScreen extends Screen {
    private static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
    private String status = "";

    public BjScreen() {
        super(Text.literal("Blackjack Reader"));
    }

    @Override
    protected void init() {
        CardDatabase.Data cfg = CardDatabase.config();
        int cx = width / 2;
        int y = 34;

        // Row 1: settings
        add(cx - 155, y, 100, "Box: " + (cfg.hudEnabled ? "On" : "Off"), () -> BjActions.toggleHud());
        add(cx - 50, y, 100, "Box: " + BjActions.CORNERS[cfg.corner], () -> BjActions.cycleCorner());
        add(cx + 55, y, 20, "-", () -> BjActions.setRadius(CardDatabase.config().radius - 0.5));
        add(cx + 135, y, 20, "+", () -> BjActions.setRadius(CardDatabase.config().radius + 0.5));

        // Rows: teach the card you're looking at
        y = 110;
        int bw = 30, gap = 4;
        for (int i = 0; i < RANKS.length; i++) {
            int row = i < 7 ? 0 : 1;
            int col = row == 0 ? i : i - 7;
            int count = row == 0 ? 7 : 6;
            int rowWidth = count * bw + (count - 1) * gap;
            int x = cx - rowWidth / 2 + col * (bw + gap);
            String r = RANKS[i];
            add(x, y + row * 24, bw, r, () -> BjActions.learn(r));
        }

        y += 52;
        add(cx - 155, y, 100, "Not a card", () -> BjActions.ignore());
        add(cx - 50, y, 100, "Forget this card", () -> BjActions.forget());
        add(cx + 55, y, 100, "Forget ALL cards", () -> BjActions.resetAll());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(cx - 50, height - 30, 100, 20).build());
    }

    private void add(int x, int y, int w, String label, java.util.function.Supplier<String> action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            status = action.get();
            clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = width / 2;
        ctx.drawCenteredTextWithShadow(textRenderer, title, cx, 12, 0xFFFFAA00);

        // Radius label between - and +
        ctx.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Range: " + CardDatabase.config().radius), cx + 105, 40, 0xFFFFFFFF);

        // Current reading
        TableState t = BlackjackReader.table;
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(
                "VIEWER: " + summary(t.viewer()) + "     HOST: " + summary(t.host())), cx, 64, 0xFFFFFFFF);

        String looking = BjActions.describe(BlackjackReader.lookingAt, BlackjackReader.lookingAtMap);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Card you're looking at: " + looking), cx, 80, 0xFF55FFFF);
        ctx.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Click a button to teach it what that card is:"), cx, 96, 0xFFAAAAAA);

        if (!status.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(status), cx, 192, 0xFF55FF55);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(
                "Taught cards: " + CardDatabase.config().cards.size()), cx, height - 44, 0xFF888888);
    }

    private static String summary(HandState h) {
        if (h.isEmpty()) return "-";
        String s = h.ranks().isEmpty() ? "?" : String.valueOf(h.total());
        if (h.total() > 21) s += " BUST";
        if (h.unknown() > 0) s += " (+" + h.unknown() + " unknown)";
        return s;
    }

    /** Keep the game running behind the menu. */
    @Override
    public boolean shouldPause() {
        return false;
    }
}
