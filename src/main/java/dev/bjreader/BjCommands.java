package dev.bjreader;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/**
 * /bj                - open the menu
 * /bj learn <rank>   - teach the card you're looking at
 * /bj ignore         - the map you're looking at isn't a card (header pictures, card backs)
 * /bj forget         - un-teach the card you're looking at
 * /bj what           - say what the card you're looking at is
 * /bj radius <n>     - how far away (blocks) maps are counted
 * /bj hud            - turn the on-screen box on/off
 */
public final class BjCommands {
    private BjCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                literal("bj")
                        .executes(c -> {
                            // Open after the chat screen closes
                            MinecraftClient mc = c.getSource().getClient();
                            mc.send(() -> mc.setScreen(new BjScreen()));
                            return 1;
                        })
                        .then(literal("learn").then(argument("rank", StringArgumentType.word())
                                .executes(c -> say(c.getSource(), BjActions.learn(StringArgumentType.getString(c, "rank"))))))
                        .then(literal("ignore").executes(c -> say(c.getSource(), BjActions.ignore())))
                        .then(literal("forget").executes(c -> say(c.getSource(), BjActions.forget())))
                        .then(literal("what").executes(c -> say(c.getSource(), BjActions.what())))
                        .then(literal("radius").then(argument("blocks", DoubleArgumentType.doubleArg(1, 32))
                                .executes(c -> say(c.getSource(), BjActions.setRadius(DoubleArgumentType.getDouble(c, "blocks"))))))
                        .then(literal("hud").executes(c -> say(c.getSource(), BjActions.toggleHud())))
        ));
    }

    private static int say(FabricClientCommandSource src, String msg) {
        src.sendFeedback(Text.literal("[Blackjack] " + msg));
        return 1;
    }
}
