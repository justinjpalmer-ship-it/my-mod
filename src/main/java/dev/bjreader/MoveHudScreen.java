package dev.bjreader;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag with the mouse to move the box. */
public class MoveHudScreen extends Screen {
    private final Screen parent;
    private double x, y;

    public MoveHudScreen(Screen parent) {
        super(Component.literal("Move box"));
        this.parent = parent;
        this.x = CardDatabase.config().hudX;
        this.y = CardDatabase.config().hudY;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .pos(width / 2 - 105, height - 30).size(100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reset position"), b -> { x = 4; y = 4; })
                .pos(width / 2 + 5, height - 30).size(100, 20).build());
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        x = Math.max(0, Math.min(width - HudOverlay.width(), x + deltaX));
        y = Math.max(0, Math.min(height - HudOverlay.height(), y + deltaY));
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, "Click and drag to move the box", width / 2, height / 2 - 10, 0xFFFFFF55);
        graphics.centeredText(font, "Press Done when it's where you want it", width / 2, height / 2 + 2, 0xFFAAAAAA);
        HudOverlay.draw(graphics, x, y);
    }

    @Override
    public void onClose() {
        CardDatabase.config().hudX = x;
        CardDatabase.config().hudY = y;
        CardDatabase.save();
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
