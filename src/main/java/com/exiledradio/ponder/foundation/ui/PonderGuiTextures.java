package com.exiledradio.ponder.foundation.ui;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.ScreenElement;
import com.exiledradio.ponder.util.Color;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public enum PonderGuiTextures implements ScreenElement {

	LOGO("logo", 0, 0, 32, 32, 32, 32),

	SPEECH_TOOLTIP_BACKGROUND("widgets", 0, 24, 8, 8),
	SPEECH_TOOLTIP_COLOR("widgets", 8, 24, 8, 8),

	ICON_PONDER_LEFT("widgets", 0, 2),
	ICON_PONDER_CLOSE("widgets", 1, 2),
	ICON_PONDER_RIGHT("widgets", 2, 2),
	ICON_PONDER_IDENTIFY("widgets", 3, 2),
	ICON_PONDER_REPLAY("widgets", 4, 2),
	ICON_PONDER_USER_MODE("widgets", 5, 2),
	ICON_PONDER_SLOW_MODE("widgets", 6, 2),

	ICON_DISABLE("widgets", 8, 3),
	ICON_CONFIRM("widgets", 10, 3),

	ICON_LMB("widgets", 0, 4),
	ICON_SCROLL("widgets", 1, 4),
	ICON_RMB("widgets", 2, 4);

	public final ResourceLocation location;
	private final int width, height, startX, startY, sheetWidth, sheetHeight;

	PonderGuiTextures(String location, int iconColumn, int iconRow) {
		this(location, iconColumn * 16, iconRow * 16, 16, 16);
	}

	PonderGuiTextures(String location, int startX, int startY, int width, int height) {
		this(location, startX, startY, width, height, 256, 256);
	}

	PonderGuiTextures(String location, int startX, int startY, int width, int height, int sheetWidth,
		int sheetHeight) {
		this.location = new ResourceLocation(Ponder.MOD_ID, "textures/gui/" + location + ".png");
		this.width = width;
		this.height = height;
		this.startX = startX;
		this.startY = startY;
		this.sheetWidth = sheetWidth;
		this.sheetHeight = sheetHeight;
	}

	public void bind() {
		Minecraft.getMinecraft().getTextureManager().bindTexture(location);
	}

	@Override
	public void render(int x, int y) {
		bind();
		GlStateManager.enableBlend();
		GlStateManager.color(1, 1, 1, 1);
		Gui.drawModalRectWithCustomSizedTexture(x, y, startX, startY, width, height, sheetWidth, sheetHeight);
	}

	public void render(int x, int y, int argb) {
		bind();
		GlStateManager.enableBlend();
		GlStateManager.color(Color.red(argb) / 255f, Color.green(argb) / 255f, Color.blue(argb) / 255f,
			Color.alpha(argb) / 255f);
		Gui.drawModalRectWithCustomSizedTexture(x, y, startX, startY, width, height, sheetWidth, sheetHeight);
		GlStateManager.color(1, 1, 1, 1);
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}
}
