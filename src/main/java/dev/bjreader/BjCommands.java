package dev.bjreader;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

/** /bj (menu), /bj learn <rank>, /bj ignore, /bj forget, /bj what, /bj radius <n>, /bj hud */
public final class BjCommands {
    private BjCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> dispatcher.register(
                literal("bj")
                        .executes(c -> {
                            Minecraft mc = c.getSource().getClient();
                            mc.execute(() -> mc.gui.setScreen(new BjScreen()));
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
        src.sendFeedback(Component.literal("[Blackjack] " + msg));
        return 1;
    }
}
