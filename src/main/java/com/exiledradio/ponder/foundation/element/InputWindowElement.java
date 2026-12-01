package com.exiledradio.ponder.foundation.element;

import javax.annotation.Nullable;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.PonderPalette;
import com.exiledradio.ponder.api.Pointing;
import com.exiledradio.ponder.api.ScreenElement;
import com.exiledradio.ponder.api.element.InputElementBuilder;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.ui.PonderGuiTextures;
import com.exiledradio.ponder.foundation.ui.PonderUI;
import com.exiledradio.ponder.foundation.ui.UIRenderHelper;
import com.exiledradio.ponder.util.Color;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;

public class InputWindowElement extends AnimatedOverlayElementBase {

	private final Vec3d sceneSpace;
	private final Pointing direction;
	@Nullable
	ResourceLocation key;
	@Nullable
	ScreenElement icon;
	ItemStack item = ItemStack.EMPTY;

	public InputWindowElement(Vec3d sceneSpace, Pointing direction) {
		this.sceneSpace = sceneSpace;
		this.direction = direction;
	}

	public InputElementBuilder builder() {
		return new Builder();
	}

	private class Builder implements InputElementBuilder {

		@Override
		public InputElementBuilder withItem(ItemStack stack) {
			item = stack;
			return this;
		}

		@Override
		public InputElementBuilder leftClick() {
			icon = PonderGuiTextures.ICON_LMB;
			return this;
		}

		@Override
		public InputElementBuilder scroll() {
			icon = PonderGuiTextures.ICON_SCROLL;
			return this;
		}

		@Override
		public InputElementBuilder rightClick() {
			icon = PonderGuiTextures.ICON_RMB;
			return this;
		}

		@Override
		public InputElementBuilder showing(ScreenElement screenElement) {
			icon = screenElement;
			return this;
		}

		@Override
		public InputElementBuilder whileSneaking() {
			key = new ResourceLocation(Ponder.MOD_ID, "sneak_and");
			return this;
		}

		@Override
		public InputElementBuilder whileCTRL() {
			key = new ResourceLocation(Ponder.MOD_ID, "ctrl_and");
			return this;
		}
	}

	@Override
	public void render(PonderScene scene, PonderUI screen, float partialTicks, float fade) {
		FontRenderer font = screen.getFontRenderer();
		int width = 0;
		int height = 0;

		float xFade = direction == Pointing.RIGHT ? -1 : direction == Pointing.LEFT ? 1 : 0;
		float yFade = direction == Pointing.DOWN ? -1 : direction == Pointing.UP ? 1 : 0;
		xFade *= 10 * (1 - fade);
		yFade *= 10 * (1 - fade);

		boolean hasItem = !item.isEmpty();
		boolean hasText = key != null;
		boolean hasIcon = icon != null;
		int keyWidth = 0;
		String text = hasText ? PonderIndex.getLangAccess().getShared(key) : "";

		if (fade < 1 / 16f)
			return;
		Vec3d sceneToScreen = scene.getTransform().sceneToScreen(sceneSpace, partialTicks);

		if (hasIcon) {
			width += 24;
			height = 24;
		}
		if (hasText) {
			keyWidth = font.getStringWidth(text);
			width += keyWidth;
		}
		if (hasItem) {
			width += 24;
			height = 24;
		}

		GlStateManager.pushMatrix();
		GlStateManager.translate(sceneToScreen.x + xFade, sceneToScreen.y + yFade, 400);
		PonderUI.renderSpeechBox(0, 0, width, height, false, direction, true);
		GlStateManager.translate(0, 0, 100);

		if (hasText)
			font.drawString(text, 2, (int) ((height - font.FONT_HEIGHT) / 2f + 2),
				Color.scaleAlphaForText(PonderPalette.WHITE.getColor(), fade), false);

		if (hasIcon) {
			GlStateManager.pushMatrix();
			GlStateManager.translate(keyWidth, 0, 0);
			GlStateManager.scale(1.5f, 1.5f, 1.5f);
			GlStateManager.color(1, 1, 1, fade);
			icon.render(0, 0);
			GlStateManager.color(1, 1, 1, 1);
			GlStateManager.popMatrix();
		}

		if (hasItem)
			UIRenderHelper.renderItem(item, keyWidth + (hasIcon ? 24 : 0), 0, 0, 1.5f);

		GlStateManager.popMatrix();
	}
}
