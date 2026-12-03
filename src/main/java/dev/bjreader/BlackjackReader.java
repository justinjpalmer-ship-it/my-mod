package dev.bjreader;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.decoration.ItemFrameEntity;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlackjackReader implements ClientModInitializer {
    public static final String MOD_ID = "blackjackreader";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Latest scanned table, refreshed a few times per second. */
    public static volatile TableState table = TableState.EMPTY;
    /** What the map you're looking at is (null = unknown) */
    public static volatile String lookingAt = null;
    public static volatile boolean lookingAtMap = false;

    public static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        CardDatabase.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blackjackreader.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "category.blackjackreader"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new BjScreen());
            }

            if (client.player == null || client.world == null) {
                table = TableState.EMPTY;
                lookingAt = null;
                lookingAtMap = false;
                return;
            }
            // Scan every 5 ticks (4 times a second) - plenty fast, very cheap.
            if (client.world.getTime() % 5 == 0) {
                table = HandScanner.scan(client);
                ItemFrameEntity frame = HandScanner.lookedAt(client);
                lookingAtMap = frame != null;
                lookingAt = frame == null ? null : CardReader.identify(frame.getHeldItemStack(), client.world);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> HudOverlay.render(drawContext));

        BjCommands.register();
        LOGGER.info("Blackjack Reader loaded");
    }
}
