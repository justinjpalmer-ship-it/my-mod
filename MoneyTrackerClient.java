package com.moneytracker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MoneyTrackerClient implements ClientModInitializer {
	// Matches a scoreboard line like "Money $1.25M" or "Money: 12,345".
	private static final Pattern MONEY = Pattern.compile(
			"(?i)money\\D*?\\$?\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([kmbt])?");

	private static Double startMoney = null;   // balance when you joined
	private static Double currentMoney = null; // latest balance read
	private static int tickCounter = 0;

	@Override
	public void onInitializeClient() {
		// New server join = new session, so the +/- starts from zero again.
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			startMoney = null;
			currentMoney = null;
		});

		// Read the scoreboard twice a second (every 10 ticks).
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (++tickCounter % 10 != 0) return;
			Double money = readMoney(client);
			if (money != null) {
				currentMoney = money;
				if (startMoney == null) startMoney = money;
			}
		});

		HudElementRegistry.addLast(
				Identifier.fromNamespaceAndPath(MoneyTracker.MOD_ID, "money_hud"),
				(graphics, deltaTracker) -> render(graphics));
	}

	private static Double readMoney(Minecraft client) {
		if (client.level == null) return null;
		Scoreboard board = client.level.getScoreboard();
		Objective sidebar = board.getDisplayObjective(DisplaySlot.SIDEBAR);
		if (sidebar == null) return null;

		for (PlayerScoreEntry entry : board.listPlayerScores(sidebar)) {
			// Servers often hide the real text in the team prefix/suffix,
			// so build the line exactly the way the sidebar shows it.
			PlayerTeam team = board.getPlayersTeam(entry.owner());
			Component name = entry.display() != null
					? entry.display()
					: PlayerTeam.formatNameForTeam(team, Component.literal(entry.owner()));
			String line = name.getString().replaceAll("§.", "");

			Double value = parse(line);
			if (value != null) return value;
		}
		return null;
	}

	static Double parse(String line) {
		Matcher m = MONEY.matcher(line);
		if (!m.find()) return null;
		double n = Double.parseDouble(m.group(1).replace(",", ""));
		String suffix = m.group(2) == null ? "" : m.group(2).toLowerCase(Locale.ROOT);
		switch (suffix) {
			case "k" -> n *= 1_000d;
			case "m" -> n *= 1_000_000d;
			case "b" -> n *= 1_000_000_000d;
			case "t" -> n *= 1_000_000_000_000d;
			default -> { }
		}
		return n;
	}

	private static void render(GuiGraphics graphics) {
		Minecraft client = Minecraft.getInstance();
		if (currentMoney == null || startMoney == null || client.options.hideGui) return;

		double diff = currentMoney - startMoney;
		String arrow = diff > 0 ? "▲ +" : diff < 0 ? "▼ -" : "● ";
		int colour = diff > 0 ? 0xFF55FF55 : diff < 0 ? 0xFFFF5555 : 0xFFAAAAAA;

		String line1 = "$" + shorten(currentMoney);
		String line2 = arrow + "$" + shorten(Math.abs(diff)) + " this session";

		int x = 4, y = 4;
		int width = Math.max(client.font.width(line1), client.font.width(line2)) + 6;
		graphics.fill(x - 2, y - 2, x + width - 2, y + 21, 0x80000000);
		graphics.drawString(client.font, line1, x + 1, y, 0xFFFFFFFF);
		graphics.drawString(client.font, line2, x + 1, y + 10, colour);
	}

	private static String shorten(double n) {
		if (n >= 1e12) return String.format(Locale.ROOT, "%.2fT", n / 1e12);
		if (n >= 1e9) return String.format(Locale.ROOT, "%.2fB", n / 1e9);
		if (n >= 1e6) return String.format(Locale.ROOT, "%.2fM", n / 1e6);
		if (n >= 1e3) return String.format(Locale.ROOT, "%.2fK", n / 1e3);
		return String.format(Locale.ROOT, "%.0f", n);
	}
}
