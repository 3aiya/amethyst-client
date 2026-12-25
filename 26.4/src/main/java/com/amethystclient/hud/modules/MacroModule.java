package com.amethystclient.hud.modules;

import com.amethystclient.hud.Category;
import com.amethystclient.hud.ClientModule;
import com.amethystclient.hud.setting.SliderSetting;
import com.amethystclient.macro.MacroRunner;

/**
 * Macros: keys that send a chat message or command. This module is the on/off switch and the delay;
 * the macros themselves are made in the "Macro Editor" row under it (see MacroScreen).
 */
public class MacroModule extends ClientModule {
	private final SliderSetting delay;

	public MacroModule() {
		super("macros", "Macros", "Keys that send a chat message or command", Category.PLAYER, true);
		delay = slider("delay", "Delay between lines", 0, 40, 1, 10, v -> Math.round(v) + " ticks");
	}

	@Override
	public void tick() {
		if (enabled()) {
			MacroRunner.tick((int) Math.round(delay.get()));
		}
	}

	@Override
	protected void onDisable() {
		MacroRunner.clear();
	}

	@Override
	public void onJoinWorld() {
		MacroRunner.clear();
	}
}
