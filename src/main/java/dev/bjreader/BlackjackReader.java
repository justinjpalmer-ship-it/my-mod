package dev.bjreader;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlackjackReader implements ClientModInitializer {
    public static final String MOD_ID = "blackjackreader";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Latest scanned table, refreshed a few times per second. */
    public static volatile TableState table = TableState.EMPTY;

    @Override
    public void onInitializeClient() {
        CardDatabase.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                table = TableState.EMPTY;
                return;
            }
            // Scan every 5 ticks (4 times a second) - plenty fast, very cheap.
            if (client.world.getTime() % 5 == 0) {
                table = HandScanner.scan(client);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> HudOverlay.render(drawContext));

        BjCommands.register();
        LOGGER.info("Blackjack Reader loaded");
    }
}
