package com.moneytracker;

import net.fabricmc.api.ModInitializer;

public class MoneyTracker implements ModInitializer {
	public static final String MOD_ID = "money-tracker";

	@Override
	public void onInitialize() {
		// Client-only mod: all the work happens in MoneyTrackerClient.
	}
}
