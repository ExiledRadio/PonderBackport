package com.exiledradio.ponder.foundation.ui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

/** Screen history for "Think Back": every Ponder screen remembers the screens it was opened from. */
public final class ScreenOpener {

	private static final Deque<GuiScreen> backStack = new ArrayDeque<>();

	private ScreenOpener() {
	}

	/** Opens {@code screen}, remembering the current screen so the back button returns to it. */
	public static void transitionTo(GuiScreen screen) {
		Minecraft mc = Minecraft.getMinecraft();
		GuiScreen current = mc.currentScreen;
		if (current != null) {
			if (current instanceof NavigatableScreen && ((NavigatableScreen) current).isEquivalentTo(screen))
				return;
			backStack.push(current);
		}
		NavigatableScreen.opening = true;
		mc.displayGuiScreen(screen);
		NavigatableScreen.opening = false;
	}

	public static void open(GuiScreen screen) {
		Minecraft.getMinecraft().displayGuiScreen(screen);
	}

	public static void openPreviousScreen() {
		if (backStack.isEmpty())
			return;
		GuiScreen previous = backStack.pop();
		Minecraft.getMinecraft().displayGuiScreen(previous);
	}

	@Nullable
	public static GuiScreen getBackStepScreen() {
		return backStack.peek();
	}

	public static List<GuiScreen> getScreenHistory() {
		return new ArrayList<>(backStack);
	}

	public static void clearStack() {
		backStack.clear();
	}
}
