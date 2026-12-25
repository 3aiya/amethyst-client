package com.amethystclient.hud;

import org.lwjgl.sdl.SDLKeyboard;

/**
 * Key and mouse button codes, in GLFW's numbering.
 *
 * <p>Minecraft 26.3 replaced GLFW with SDL, which numbers keys (Right Shift is 344 in GLFW, 229 in
 * SDL) and mouse buttons (left is 0 in GLFW, 1 in SDL) differently. The mod's saved keybinds and
 * macros use GLFW codes, and the same config folder can be opened by an older Minecraft version, so
 * the mod keeps using GLFW codes everywhere and only translates where it talks to the game.
 */
public final class Keys {
	public static final int KEY_SPACE = 32;
	public static final int KEY_ESCAPE = 256;
	public static final int KEY_ENTER = 257;
	public static final int KEY_TAB = 258;
	public static final int KEY_BACKSPACE = 259;
	public static final int KEY_INSERT = 260;
	public static final int KEY_DELETE = 261;
	public static final int KEY_RIGHT = 262;
	public static final int KEY_LEFT = 263;
	public static final int KEY_DOWN = 264;
	public static final int KEY_UP = 265;
	public static final int KEY_PAGE_UP = 266;
	public static final int KEY_PAGE_DOWN = 267;
	public static final int KEY_HOME = 268;
	public static final int KEY_END = 269;
	public static final int KEY_CAPS_LOCK = 280;
	public static final int KEY_F1 = 290;
	public static final int KEY_F25 = 314;
	public static final int KEY_KP_0 = 320;
	public static final int KEY_KP_9 = 329;
	public static final int KEY_LEFT_SHIFT = 340;
	public static final int KEY_LEFT_CONTROL = 341;
	public static final int KEY_LEFT_ALT = 342;
	public static final int KEY_RIGHT_SHIFT = 344;
	public static final int KEY_RIGHT_CONTROL = 345;
	public static final int KEY_RIGHT_ALT = 346;

	public static final int MOUSE_BUTTON_LEFT = 0;
	public static final int MOUSE_BUTTON_RIGHT = 1;
	public static final int MOUSE_BUTTON_MIDDLE = 2;

	/** The first GLFW code that isn't a printable key. */
	private static final int FIRST_FUNCTION_KEY = 256;
	private static final int KEY_KP_DECIMAL = 330;
	/** What the number pad types, from {@link #KEY_KP_0} on. */
	private static final String KEYPAD = "0123456789./*-+";

	/** Index: GLFW code, value: SDL scancode. 0 (SDL's "unknown") where there is no match. */
	private static final int[] TO_SDL = new int[349];
	/** Index: SDL scancode, value: GLFW code or 0. */
	private static final int[] TO_GLFW = new int[512];

	static {
		range('A', 4, 26);
		range('1', 30, 9);
		map('0', 39);
		map(KEY_ENTER, 40);
		map(KEY_ESCAPE, 41);
		map(KEY_BACKSPACE, 42);
		map(KEY_TAB, 43);
		map(KEY_SPACE, 44);
		map('-', 45);
		map('=', 46);
		map('[', 47);
		map(']', 48);
		map('\\', 49);
		map(161, 50); // World 1: the extra key next to Enter on ISO keyboards
		map(';', 51);
		map('\'', 52);
		map('`', 53);
		map(',', 54);
		map('.', 55);
		map('/', 56);
		map(KEY_CAPS_LOCK, 57);
		range(KEY_F1, 58, 12);
		map(283, 70); // Print Screen
		map(281, 71); // Scroll Lock
		map(284, 72); // Pause
		map(KEY_INSERT, 73);
		map(KEY_HOME, 74);
		map(KEY_PAGE_UP, 75);
		map(KEY_DELETE, 76);
		map(KEY_END, 77);
		map(KEY_PAGE_DOWN, 78);
		map(KEY_RIGHT, 79);
		map(KEY_LEFT, 80);
		map(KEY_DOWN, 81);
		map(KEY_UP, 82);
		map(282, 83); // Num Lock
		range(331, 84, 5); // Keypad / * - + Enter
		range(KEY_KP_0 + 1, 89, 9);
		map(KEY_KP_0, 98);
		map(KEY_KP_DECIMAL, 99);
		map(162, 100); // World 2: the extra key next to Left Shift on ISO keyboards
		map(348, 101); // Menu
		map(336, 103); // Keypad =
		range(KEY_F1 + 12, 104, 12);
		map(KEY_LEFT_CONTROL, 224);
		map(KEY_LEFT_SHIFT, 225);
		map(KEY_LEFT_ALT, 226);
		map(343, 227); // Left Windows/Command
		map(KEY_RIGHT_CONTROL, 228);
		map(KEY_RIGHT_SHIFT, 229);
		map(KEY_RIGHT_ALT, 230);
		map(347, 231); // Right Windows/Command
	}

	private Keys() {
	}

	private static void map(int glfw, int sdl) {
		TO_SDL[glfw] = sdl;
		TO_GLFW[sdl] = glfw;
	}

	private static void range(int glfw, int sdl, int count) {
		for (int i = 0; i < count; i++) {
			map(glfw + i, sdl + i);
		}
	}

	/** The GLFW code of an SDL scancode, or 0 for a key GLFW doesn't know (media keys and such). */
	public static int fromSdl(int scancode) {
		return scancode >= 0 && scancode < TO_GLFW.length ? TO_GLFW[scancode] : 0;
	}

	/** The SDL scancode of a GLFW code, or 0 (never pressed) if there is none. */
	public static int toSdl(int key) {
		return key >= 0 && key < TO_SDL.length ? TO_SDL[key] : 0;
	}

	/** SDL counts buttons left, middle, right from 1; GLFW counts left, right, middle from 0. */
	public static int buttonFromSdl(int button) {
		return switch (button) {
			case 1 -> MOUSE_BUTTON_LEFT;
			case 2 -> MOUSE_BUTTON_MIDDLE;
			case 3 -> MOUSE_BUTTON_RIGHT;
			default -> button - 1;
		};
	}

	/** The reverse of {@link #buttonFromSdl}. */
	public static int buttonToSdl(int button) {
		return switch (button) {
			case MOUSE_BUTTON_LEFT -> 1;
			case MOUSE_BUTTON_MIDDLE -> 2;
			case MOUSE_BUTTON_RIGHT -> 3;
			default -> button + 1;
		};
	}

	/** What a key types without modifiers in the player's keyboard layout, or null if nothing. */
	public static String typed(int key) {
		if (key >= KEY_KP_0 && key < KEY_KP_0 + KEYPAD.length()) {
			return String.valueOf(KEYPAD.charAt(key - KEY_KP_0));
		}
		int scancode = toSdl(key);
		if (scancode == 0 || key >= FIRST_FUNCTION_KEY) {
			return null;
		}
		// For a printable key, SDL's keycode is the character itself.
		int keycode = SDLKeyboard.SDL_GetKeyFromScancode(scancode, (short) 0, false);
		return Character.isValidCodePoint(keycode) && keycode > ' ' && !Character.isISOControl(keycode)
				? Character.toString(keycode)
				: null;
	}
}
