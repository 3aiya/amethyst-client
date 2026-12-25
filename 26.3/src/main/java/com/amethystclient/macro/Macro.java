package com.amethystclient.macro;

/**
 * One macro: a key and the text it sends. {@link #text} is a chat message, or a command if it starts
 * with "/". Several lines can be chained with {@code ;;}, e.g. {@code /home ;; hello}.
 */
public final class Macro {
	public String name = "";
	public String text = "";
	/** GLFW key code, or 0 for none. */
	public int key;
	public boolean enabled = true;
}
