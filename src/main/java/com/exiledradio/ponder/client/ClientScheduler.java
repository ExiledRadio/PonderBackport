package com.exiledradio.ponder.client;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Opens a screen on the next client tick, after a chat command has closed the chat screen. */
public final class ClientScheduler {

	@Nullable
	private static GuiScreen pending;

	private ClientScheduler() {
	}

	public static void openNextTick(GuiScreen screen) {
		pending = screen;
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.START) {
			PonderTooltipHandler.tick();
			return;
		}
		if (pending != null) {
			GuiScreen screen = pending;
			pending = null;
			Minecraft.getMinecraft().displayGuiScreen(screen);
		}
	}
}
