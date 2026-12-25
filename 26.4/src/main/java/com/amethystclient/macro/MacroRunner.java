package com.amethystclient.macro;

import com.amethystclient.hud.Game;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

/**
 * Watches the macro keys and sends each pressed macro's lines, one every {@code delayTicks} so a
 * server's chat rate limit isn't tripped. Keys pressed while a screen (chat, the menu) is open do
 * nothing, and a held key fires once.
 */
public final class MacroRunner {
	/** Marks the end of a line inside a macro's text. */
	public static final String SEPARATOR = ";;";
	private static final int MAX_QUEUED = 50;

	private static final Queue<String> QUEUE = new ArrayDeque<>();
	private static Map<Integer, Boolean> keysDown = new HashMap<>();
	private static int cooldown;

	private MacroRunner() {
	}

	/** Called every client tick while in a world and the Macros module is on. */
	public static void tick(int delayTicks) {
		Map<Integer, Boolean> now = new HashMap<>();
		for (Macro macro : MacroStore.all()) {
			if (macro.key > 0) {
				now.computeIfAbsent(macro.key, Game::physicalKeyDown);
			}
		}
		if (!Game.screenOpen()) {
			for (Macro macro : MacroStore.all()) {
				if (macro.enabled && macro.key > 0 && now.get(macro.key) && !keysDown.getOrDefault(macro.key, true)) {
					enqueue(macro);
				}
			}
		}
		keysDown = now;

		if (cooldown > 0) {
			cooldown--;
		} else if (!QUEUE.isEmpty()) {
			Game.send(QUEUE.poll());
			cooldown = delayTicks;
		}
	}

	private static void enqueue(Macro macro) {
		for (String line : macro.text.split(SEPARATOR)) {
			String trimmed = line.trim();
			if (!trimmed.isEmpty() && QUEUE.size() < MAX_QUEUED) {
				QUEUE.add(trimmed);
			}
		}
	}

	/** Drops anything still waiting, e.g. when the module is turned off or the world changes. */
	public static void clear() {
		QUEUE.clear();
		keysDown = new HashMap<>();
		cooldown = 0;
	}
}
