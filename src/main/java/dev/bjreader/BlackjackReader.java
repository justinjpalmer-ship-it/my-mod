package dev.bjreader;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.ItemFrame;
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

    public static KeyMapping menuKey;
    public static KeyMapping twoHandsKey;

    @Override
    public void onInitializeClient() {
        CardDatabase.load();

        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.blackjackreader.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, KeyMapping.Category.MISC));
        twoHandsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.blackjackreader.twohands", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new BjScreen());
            }

            while (twoHandsKey.consumeClick()) {
                if (client.player != null) {
                    client.player.displayClientMessage(Component.literal(BjActions.toggleTwoHands()), true);
                }
            }

            if (client.player == null || client.level == null) {
                table = TableState.EMPTY;
                lookingAt = null;
                lookingAtMap = false;
                return;
            }
            // Scan every 5 ticks (4 times a second) - plenty fast, very cheap.
            if (client.level.getGameTime() % 5 == 0) {
                table = HandScanner.scan(client);
                ItemFrame frame = HandScanner.lookedAt(client);
                lookingAtMap = frame != null;
                lookingAt = frame == null ? null : CardReader.identify(frame.getItem(), client.level);
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "box"),
                (graphics, deltaTracker) -> HudOverlay.render(graphics));

        BjCommands.register();
        LOGGER.info("Blackjack Reader loaded");
    }
}
