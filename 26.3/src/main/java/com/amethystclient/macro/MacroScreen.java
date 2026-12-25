package com.amethystclient.macro;

import com.amethystclient.hud.HudSettingsPage;
import com.amethystclient.hud.Keys;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/**
 * The macro editor, opened from the "Macro Editor" row in the menu. One line per macro: a name, the
 * text to send, its key, and a delete button. Everything is saved when the screen closes.
 */
public class MacroScreen extends Screen {
	private static final int TEXT = 0xFFEDE7F5;
	private static final int MUTED = 0xFF9C92AA;
	private static final int ROW_HEIGHT = 24;
	private static final int TOP = 36;
	private static final int FOOTER = 44;
	private static final int NAME_WIDTH = 84;
	private static final int KEY_WIDTH = 64;
	private static final int DELETE_WIDTH = 20;
	private static final int GAP = 4;

	private final Screen parent;
	private final List<Macro> macros = MacroStore.all();
	private int scroll;
	/** The macro waiting for a key press, or null. */
	private Macro listening;

	public MacroScreen(Screen parent) {
		super(Component.literal("Macros"));
		this.parent = parent;
	}

	/** Opens the editor on top of whatever screen is showing; closing it goes back there. */
	public static void open() {
		Minecraft client = Minecraft.getInstance();
		client.gui.setScreen(new MacroScreen(client.gui.screen()));
	}

	private int contentWidth() {
		return Math.min(width - 16, 480);
	}

	private int contentX() {
		return (width - contentWidth()) / 2;
	}

	private int visibleRows() {
		return Math.max(1, (height - TOP - FOOTER) / ROW_HEIGHT);
	}

	private int maxScroll() {
		return Math.max(0, macros.size() - visibleRows());
	}

	@Override
	protected void init() {
		scroll = Math.clamp(scroll, 0, maxScroll());
		int x = contentX();
		int textWidth = contentWidth() - NAME_WIDTH - KEY_WIDTH - DELETE_WIDTH - GAP * 3;

		for (int i = 0; i < visibleRows() && scroll + i < macros.size(); i++) {
			Macro macro = macros.get(scroll + i);
			int y = TOP + i * ROW_HEIGHT;

			EditBox name = new EditBox(font, x, y, NAME_WIDTH, 18, Component.literal("Name"));
			name.setMaxLength(24);
			name.setHint(Component.literal("Name"));
			name.setValue(macro.name);
			name.setResponder(value -> macro.name = value);
			addRenderableWidget(name);

			EditBox text = new EditBox(font, x + NAME_WIDTH + GAP, y, textWidth, 18, Component.literal("Text"));
			text.setMaxLength(256);
			text.setHint(Component.literal("/command or message  (;; between lines)"));
			text.setValue(macro.text);
			text.setResponder(value -> macro.text = value);
			addRenderableWidget(text);

			String keyLabel = listening == macro ? "..." : macro.key > 0 ? HudSettingsPage.keyName(macro.key) : "Key";
			addRenderableWidget(Button.builder(Component.literal(keyLabel), b -> {
				listening = listening == macro ? null : macro;
				rebuildWidgets();
			}).bounds(x + NAME_WIDTH + GAP + textWidth + GAP, y - 1, KEY_WIDTH, 20).build());

			addRenderableWidget(Button.builder(Component.literal("X"), b -> {
				macros.remove(macro);
				listening = null;
				rebuildWidgets();
			}).bounds(x + contentWidth() - DELETE_WIDTH, y - 1, DELETE_WIDTH, 20).build());
		}

		int footerY = height - 28;
		Button add = addRenderableWidget(Button.builder(Component.literal("Add macro"), b -> {
			Macro macro = new Macro();
			macro.name = "Macro " + (macros.size() + 1);
			macros.add(macro);
			scroll = maxScroll();
			rebuildWidgets();
		}).bounds(x, footerY, contentWidth() / 2 - 2, 20).build());
		add.active = macros.size() < MacroStore.MAX_MACROS;
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(x + contentWidth() / 2 + 2, footerY, contentWidth() / 2 - 2, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		graphics.text(font, "Macros", contentX(), 10, TEXT, true);
		String hint = listening != null
				? "Press a key for the macro  ·  Backspace clears  ·  Esc cancels"
				: "Starts with / = command  ·  ;; separates lines  ·  macros are on while the Macros module is";
		graphics.text(font, hint, contentX(), 22, MUTED, false);
		if (macros.isEmpty()) {
			String empty = "No macros yet. Press \"Add macro\".";
			graphics.text(font, empty, (width - font.width(empty)) / 2, TOP + 8, MUTED, false);
		}
		if (maxScroll() > 0) {
			String page = (scroll + 1) + "-" + Math.min(macros.size(), scroll + visibleRows()) + " / " + macros.size();
			graphics.text(font, page, contentX() + contentWidth() - font.width(page), 10, MUTED, false);
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (listening != null) {
			int key = Keys.fromSdl(event.key());
			if (key == Keys.KEY_BACKSPACE || key == Keys.KEY_DELETE) {
				listening.key = 0;
			} else if (key != Keys.KEY_ESCAPE) {
				listening.key = key;
			}
			listening = null;
			rebuildWidgets();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (maxScroll() > 0) {
			scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll());
			rebuildWidgets();
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	@Override
	public void removed() {
		MacroStore.save();
	}
}
