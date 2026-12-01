package com.exiledradio.ponder.foundation.element;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.exiledradio.ponder.api.PonderPalette;
import com.exiledradio.ponder.api.element.TextElementBuilder;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.ui.PonderUI;
import com.exiledradio.ponder.foundation.ui.UIRenderHelper;
import com.exiledradio.ponder.util.Color;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;

public class TextWindowElement extends AnimatedOverlayElementBase {

	public static final int[] COLOR_WINDOW_BORDER = {0x607a6000, 0x207a6000};

	Supplier<String> textGetter = () -> "(?) No text was provided";
	@Nullable
	String bakedText;

	// from 0 to 200
	int y;
	@Nullable
	Vec3d vec;
	boolean nearScene = false;
	PonderPalette palette = PonderPalette.WHITE;

	public TextElementBuilder builder(PonderScene scene) {
		return new Builder(scene);
	}

	private class Builder implements TextElementBuilder {

		private final PonderScene scene;

		Builder(PonderScene scene) {
			this.scene = scene;
		}

		@Override
		public TextElementBuilder colored(PonderPalette color) {
			palette = color;
			return this;
		}

		@Override
		public TextElementBuilder pointAt(Vec3d target) {
			vec = target;
			return this;
		}

		@Override
		public TextElementBuilder independent(int offset) {
			y = offset;
			return this;
		}

		@Override
		public TextElementBuilder text(String defaultText) {
			textGetter = scene.registerText(defaultText);
			return this;
		}

		@Override
		public TextElementBuilder text(String defaultText, Object... params) {
			textGetter = scene.registerText(defaultText, params);
			return this;
		}

		@Override
		public TextElementBuilder sharedText(ResourceLocation key) {
			textGetter = () -> PonderIndex.getLangAccess().getShared(key);
			return this;
		}

		@Override
		public TextElementBuilder sharedText(ResourceLocation key, Object... params) {
			textGetter = () -> PonderIndex.getLangAccess().getShared(key, params);
			return this;
		}

		@Override
		public TextElementBuilder sharedText(String key) {
			return sharedText(new ResourceLocation(scene.getNamespace(), key));
		}

		@Override
		public TextElementBuilder sharedText(String key, Object... params) {
			return sharedText(new ResourceLocation(scene.getNamespace(), key), params);
		}

		@Override
		public TextElementBuilder placeNearTarget() {
			nearScene = true;
			return this;
		}

		@Override
		public TextElementBuilder attachKeyFrame() {
			scene.builder().addLazyKeyframe();
			return this;
		}
	}

	@Override
	public void render(PonderScene scene, PonderUI screen, float partialTicks, float fade) {
		if (bakedText == null)
			bakedText = textGetter.get();
		if (fade < 1 / 16f)
			return;

		PonderScene.SceneTransform transform = scene.getTransform();
		Vec3d sceneToScreen = vec != null ? transform.sceneToScreen(vec, partialTicks)
			: new Vec3d(screen.width / 2f, (screen.height - 200) / 2f + y - 8, 0);

		boolean settled = transform.xRotation.settled() && transform.yRotation.settled();
		float pY = settled ? (int) sceneToScreen.y : (float) sceneToScreen.y;

		float yDiff = (float) ((screen.height / 2f - sceneToScreen.y - 10) / 100f);
		float lerpT = yDiff * yDiff;
		float targetX = screen.width * (6f / 8 + (5f / 8 - 6f / 8) * lerpT);

		if (nearScene)
			targetX = (float) Math.min(targetX, sceneToScreen.x + 50);
		if (settled)
			targetX = (int) targetX;

		FontRenderer font = screen.getFontRenderer();
		int textWidth = (int) Math.min(screen.width - targetX, 180);
		List<String> lines = font.listFormattedStringToWidth(bakedText, textWidth);
		int boxWidth = 0;
		for (String line : lines)
			boxWidth = Math.max(boxWidth, font.getStringWidth(line));
		int boxHeight = lines.size() * font.FONT_HEIGHT;

		GlStateManager.pushMatrix();
		GlStateManager.translate(0, pY, 400);

		UIRenderHelper.drawBox(targetX - 10, 3, boxWidth, boxHeight - 1, -101, UIRenderHelper.BACKGROUND_FLAT,
			COLOR_WINDOW_BORDER[0], COLOR_WINDOW_BORDER[1], 1);

		int brighter = Color.mix(palette.getColor(), 0xffffffdd, 0.5f);
		if (vec != null) {
			GlStateManager.pushMatrix();
			GlStateManager.translate(sceneToScreen.x, 0, 0);
			double lineTarget = (targetX - sceneToScreen.x) * fade;
			GlStateManager.scale((float) lineTarget, 1, 1);
			UIRenderHelper.drawGradientRect(-100, 0, 0, 1, 1, brighter, brighter);
			UIRenderHelper.drawGradientRect(-100, 0, 1, 1, 2, 0xff494949, 0xff393939);
			GlStateManager.popMatrix();
		}

		GlStateManager.translate(0, 0, 400);
		for (int i = 0; i < lines.size(); i++)
			font.drawString(lines.get(i), (int) (targetX - 10), 3 + 9 * i, Color.scaleAlphaForText(brighter, fade), false);
		GlStateManager.popMatrix();
	}

	public PonderPalette getPalette() {
		return palette;
	}
}
