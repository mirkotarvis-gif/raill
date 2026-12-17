package com.railswap.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class RailSwapConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("railswap.json");

	public static final int MAX_DELAY = 40;

	public boolean enabled = true;
	/** Ticks (20 = 1 second) to wait after placing a rail before switching. 0 = next tick. */
	public int delayTicks = 2;

	private static RailSwapConfig instance = new RailSwapConfig();

	public static RailSwapConfig get() { return instance; }

	public static void load() {
		try {
			if (Files.exists(FILE)) {
				RailSwapConfig c = GSON.fromJson(Files.readString(FILE), RailSwapConfig.class);
				if (c != null) instance = c;
			}
		} catch (Exception e) {
			System.err.println("[RailSwap] Failed to read config, using defaults: " + e);
		}
		instance.delayTicks = Math.max(0, Math.min(MAX_DELAY, instance.delayTicks));
		save();
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			System.err.println("[RailSwap] Failed to save config: " + e);
		}
	}
}
