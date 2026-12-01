package com.exiledradio.ponder.client;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.settings.KeyConflictContext;

public final class PonderKeybinds {

	/** GUI context, so the default W never conflicts with walking forward. */
	public static final KeyBinding PONDER = new KeyBinding("key.ponder.ponder", KeyConflictContext.GUI,
		Keyboard.KEY_W, "key.categories.ponder");

	private PonderKeybinds() {
	}

	/** Polls the key directly: key bindings do not update while a GUI is open. */
	public static boolean isPonderDown() {
		int code = PONDER.getKeyCode();
		if (code == 0)
			return false;
		try {
			return code < 0 ? Mouse.isButtonDown(code + 100) : Keyboard.isKeyDown(code);
		} catch (Exception e) {
			return false;
		}
	}
}
