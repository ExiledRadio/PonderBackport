package com.exiledradio.ponder.foundation.ui;

import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.util.Color;
import com.exiledradio.ponder.util.LerpedFloat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;

public class PonderProgressBar {

	public static final int[] BAR_COLORS = {0x80aaaadd, 0x50aaaadd};

	private final PonderUI ponder;
	private final int x, y, width, height;
	private final LerpedFloat progress = LerpedFloat.linear().startWithValue(0);
	private boolean hovered;

	public PonderProgressBar(PonderUI ponder, int x, int y, int width, int height) {
		this.ponder = ponder;
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
	}

	public void tick() {
		progress.chase(ponder.getActiveScene().getSceneProgress(), .5f, LerpedFloat.Chaser.EXP);
		progress.tickChaser();
	}

	public boolean isMouseOver(double mouseX, double mouseY) {
		return ponder.getActiveScene().getKeyframeCount() > 0 && mouseX >= x && mouseX < x + width + 4
			&& mouseY >= y - 3 && mouseY < y + height + 20;
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button != 0 || !isMouseOver(mouseX, mouseY))
			return false;
		PonderScene activeScene = ponder.getActiveScene();
		int keyframeIndex = getHoveredKeyframeIndex(activeScene, mouseX);
		if (keyframeIndex == -1)
			ponder.seekToTime(0);
		else if (keyframeIndex == activeScene.getKeyframeCount())
			ponder.seekToTime(activeScene.getTotalTime());
		else
			ponder.seekToTime(activeScene.getKeyframeTime(keyframeIndex));
		return true;
	}

	public int getHoveredKeyframeIndex(PonderScene activeScene, double mouseX) {
		int totalTime = activeScene.getTotalTime();
		int clickedAtTime = (int) ((mouseX - x) / ((double) width + 4) * totalTime);
		int lastKeyframeTime = activeScene.getKeyframeTime(activeScene.getKeyframeCount() - 1);
		int diffToEnd = totalTime - clickedAtTime;
		int diffToLast = clickedAtTime - lastKeyframeTime;
		if (diffToEnd > 0 && diffToEnd < diffToLast / 2)
			return activeScene.getKeyframeCount();
		int index = -1;
		for (int i = 0; i < activeScene.getKeyframeCount(); i++) {
			if (activeScene.getKeyframeTime(i) > clickedAtTime)
				break;
			index = i;
		}
		return index;
	}

	public void render(int mouseX, int mouseY, float partialTicks) {
		hovered = isMouseOver(mouseX, mouseY);
		UIRenderHelper.drawBox(x, y, width, height, 400, UIRenderHelper.BACKGROUND_FLAT, PonderUI.COLOR_IDLE[0],
			PonderUI.COLOR_IDLE[1], 1);

		GlStateManager.pushMatrix();
		GlStateManager.translate(x - 2, y - 2, 100);
		double barWidth = (width + 4) * progress.getValue(partialTicks);
		UIRenderHelper.drawGradientRect(310, 0, 1, barWidth, 3, BAR_COLORS[0], BAR_COLORS[0]);
		UIRenderHelper.drawGradientRect(310, 0, 3, barWidth, 4, BAR_COLORS[1], BAR_COLORS[1]);
		renderKeyframes(mouseX);
		GlStateManager.popMatrix();
	}

	private void renderKeyframes(int mouseX) {
		PonderScene activeScene = ponder.getActiveScene();
		int[] hover = {Color.withAlpha(PonderUI.COLOR_HOVER[0], 0xe0), Color.withAlpha(PonderUI.COLOR_HOVER[1], 0xe0)};
		int[] idle = {Color.withAlpha(PonderUI.COLOR_HOVER[0], 0x70), Color.withAlpha(PonderUI.COLOR_HOVER[1], 0x70)};
		int hoverIndex = hovered ? getHoveredKeyframeIndex(activeScene, mouseX) : -2;

		if (hoverIndex == -1)
			drawKeyframe(activeScene, true, 0, 0, hover[0], hover[1], 8);
		else if (hoverIndex == activeScene.getKeyframeCount())
			drawKeyframe(activeScene, true, activeScene.getTotalTime(), width + 4, hover[0], hover[1], 8);

		for (int i = 0; i < activeScene.getKeyframeCount(); i++) {
			int keyframeTime = activeScene.getKeyframeTime(i);
			int keyframePos = (int) (((float) keyframeTime) / ((float) activeScene.getTotalTime()) * (width + 2));
			boolean selected = i == hoverIndex;
			int[] colors = selected ? hover : idle;
			drawKeyframe(activeScene, selected, keyframeTime, keyframePos, colors[0], colors[1], selected ? 8 : 4);
		}
	}

	private void drawKeyframe(PonderScene activeScene, boolean selected, int keyframeTime, int keyframePos,
		int startColor, int endColor, int h) {
		if (selected) {
			FontRenderer font = Minecraft.getMinecraft().fontRenderer;
			UIRenderHelper.drawGradientRect(320, keyframePos, 10, keyframePos + 1, 10 + h, endColor, startColor);
			GlStateManager.pushMatrix();
			GlStateManager.translate(0, 0, 320);
			String text;
			int offset;
			if (activeScene.getCurrentTime() < keyframeTime) {
				text = ">";
				offset = -1 - font.getStringWidth(text);
			} else {
				text = "<";
				offset = 3;
			}
			font.drawString(text, keyframePos + offset, 10, endColor, false);
			GlStateManager.popMatrix();
		}
		UIRenderHelper.drawGradientRect(400, keyframePos, -1, keyframePos + 1, 2 + h, startColor, endColor);
	}
}
