package dev.bjreader;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/**
 * /bj learn <rank>   - teach the card you're looking at
 * /bj ignore         - the map you're looking at isn't a card (header pictures, card backs)
 * /bj forget         - un-teach the card you're looking at
 * /bj what           - say what the card you're looking at is
 * /bj radius <n>     - how far away (blocks) cards count as your hand
 * /bj hud            - turn the on-screen display on/off
 */
public final class BjCommands {
    private BjCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                literal("bj")
                        .then(literal("learn").then(argument("rank", StringArgumentType.word())
                                .executes(c -> learn(c.getSource(), StringArgumentType.getString(c, "rank")))))
                        .then(literal("ignore").executes(c -> ignore(c.getSource())))
                        .then(literal("forget").executes(c -> forget(c.getSource())))
                        .then(literal("what").executes(c -> what(c.getSource())))
                        .then(literal("radius").then(argument("blocks", DoubleArgumentType.doubleArg(1, 32))
                                .executes(c -> radius(c.getSource(), DoubleArgumentType.getDouble(c, "blocks")))))
                        .then(literal("hud").executes(c -> toggleHud(c.getSource())))
        ));
    }

    private static String targetFingerprint(FabricClientCommandSource src) {
        ItemFrameEntity frame = HandScanner.lookedAt(src.getClient());
        if (frame == null) {
            src.sendError(Text.literal("Look straight at a card first."));
            return null;
        }
        String fp = CardReader.fingerprint(frame.getHeldItemStack(), src.getWorld());
        if (fp == null) src.sendError(Text.literal("That card's picture hasn't loaded yet - try again in a second."));
        return fp;
    }

    private static int learn(FabricClientCommandSource src, String input) {
        String rank = Ranks.normalize(input);
        if (rank == null) {
            src.sendError(Text.literal("Use A, 2-10, J, Q or K."));
            return 0;
        }
        String fp = targetFingerprint(src);
        if (fp == null) return 0;
        CardDatabase.learn(fp, rank);
        src.sendFeedback(Text.literal("Got it - that card is " + rank + "."));
        return 1;
    }

    private static int ignore(FabricClientCommandSource src) {
        String fp = targetFingerprint(src);
        if (fp == null) return 0;
        CardDatabase.learn(fp, Ranks.IGNORE);
        src.sendFeedback(Text.literal("OK - that map isn't a card, it won't be counted."));
        return 1;
    }

    private static int forget(FabricClientCommandSource src) {
        String fp = targetFingerprint(src);
        if (fp == null) return 0;
        src.sendFeedback(Text.literal(CardDatabase.forget(fp) ? "Forgot that card." : "That card wasn't taught."));
        return 1;
    }

    private static int what(FabricClientCommandSource src) {
        ItemFrameEntity frame = HandScanner.lookedAt(src.getClient());
        if (frame == null) {
            src.sendError(Text.literal("Look straight at a card first."));
            return 0;
        }
        String rank = CardReader.identify(frame.getHeldItemStack(), src.getWorld());
        src.sendFeedback(Text.literal(rank == null
                ? "Don't know this card yet. Use /bj learn <rank>, or /bj ignore if it's not a card."
                : Ranks.IGNORE.equals(rank) ? "This map is ignored (not a card)."
                : "That card is " + rank + " (worth " + (rank.equals("A") ? "1 or 11" : Ranks.value(rank)) + ")."));
        return 1;
    }

    private static int radius(FabricClientCommandSource src, double blocks) {
        CardDatabase.config().radius = blocks;
        CardDatabase.save();
        src.sendFeedback(Text.literal("Cards within " + blocks + " blocks now count as your hand."));
        return 1;
    }

    private static int toggleHud(FabricClientCommandSource src) {
        CardDatabase.config().hudEnabled = !CardDatabase.config().hudEnabled;
        CardDatabase.save();
        src.sendFeedback(Text.literal("Blackjack display " + (CardDatabase.config().hudEnabled ? "on" : "off") + "."));
        return 1;
    }
}
