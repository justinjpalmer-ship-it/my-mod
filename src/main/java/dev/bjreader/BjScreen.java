package dev.bjreader;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** The Blackjack Reader menu (press B, or type /bj). */
public class BjScreen extends Screen {
    private String status = "";

    public BjScreen() {
        super(Component.literal("Blackjack Reader"));
    }

    @Override
    protected void init() {
        CardDatabase.Data cfg = CardDatabase.config();
        int cx = width / 2;
        int y = 34;

        add(cx - 155, y, 100, "Box: " + (cfg.hudEnabled ? "On" : "Off"), BjActions::toggleHud);
        addRenderableWidget(Button.builder(Component.literal("Move box"), b -> minecraft.gui.setScreen(new MoveHudScreen(this)))
                .pos(cx - 50, y).size(100, 20).build());
        add(cx + 55, y, 20, "-", () -> BjActions.setRadius(CardDatabase.config().radius - 0.5));
        add(cx + 135, y, 20, "+", () -> BjActions.setRadius(CardDatabase.config().radius + 0.5));

        y = 110;
        int bw = 32, gap = 4;
        int rowWidth = Ranks.ALL.length * bw + (Ranks.ALL.length - 1) * gap;
        for (int i = 0; i < Ranks.ALL.length; i++) {
            String r = Ranks.ALL[i];
            add(cx - rowWidth / 2 + i * (bw + gap), y, bw, Ranks.display(r), () -> BjActions.learn(r));
        }

        y += 28;
        add(cx - 155, y, 100, "Not a card", BjActions::ignore);
        add(cx - 50, y, 100, "Forget this card", BjActions::forget);
        add(cx + 55, y, 100, "Forget ALL cards", BjActions::resetAll);
        add(cx - 50, y + 24, 100, "Viewer hands: " + (cfg.viewerTwoHands ? "2" : "1"), BjActions::toggleTwoHands);

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .pos(cx - 50, height - 30).size(100, 20).build());
    }

    private void add(int x, int y, int w, String label, Supplier<String> action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            status = action.get();
            rebuildWidgets();
        }).pos(x, y).size(w, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.extractBackground(graphics, mouseX, mouseY, delta);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int cx = width / 2;
        graphics.centeredText(font, "Blackjack Reader", cx, 12, 0xFFFFAA00);
        graphics.centeredText(font, "Range: " + CardDatabase.config().radius, cx + 105, 40, 0xFFFFFFFF);

        TableState t = BlackjackReader.table;
        String viewer = CardDatabase.config().viewerTwoHands
                ? "VIEWER 1: " + summary(t.viewer()) + "   VIEWER 2: " + summary(t.viewer2())
                : "VIEWER: " + summary(t.viewer());
        graphics.centeredText(font, viewer + "     HOST: " + summary(t.host()), cx, 64, 0xFFFFFFFF);
        graphics.centeredText(font, "Card you're looking at: "
                + BjActions.describe(BlackjackReader.lookingAt, BlackjackReader.lookingAtMap), cx, 80, 0xFF55FFFF);
        graphics.centeredText(font, "Click a button to teach it what that card is:", cx, 96, 0xFFAAAAAA);

        if (!status.isEmpty()) graphics.centeredText(font, status, cx, 192, 0xFF55FF55);
        graphics.centeredText(font, "Taught cards: " + CardDatabase.config().cards.size(), cx, height - 44, 0xFF888888);
    }

    private static String summary(HandState h) {
        if (h.isEmpty()) return "-";
        String s = h.ranks().isEmpty() ? "?" : String.valueOf(h.total());
        if (h.total() > 21) s += " BUST";
        if (h.unknown() > 0) s += " (+" + h.unknown() + " unknown)";
        return s;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
