package com.exiledradio.ponder.foundation.ui;

import java.util.Locale;

import javax.annotation.Nullable;

import com.exiledradio.ponder.api.ScreenElement;
import com.exiledradio.ponder.foundation.PonderTag;
import com.exiledradio.ponder.util.Color;
import com.exiledradio.ponder.util.LerpedFloat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

/** A 20x20 Ponder button: a box with an icon, an item or a tag, an optional key shortcut and a flash. */
public class PonderButton {

	public static final int[] COLOR_IDLE = {0x60c0c0ff, 0x30c0c0ff};
	public static final int[] COLOR_HOVER = {0xf0c0c0ff, 0xa0c0c0ff};
	public static final int[] COLOR_CLICK = {0xffffffff, 0xddffffff};
	public static final int[] COLOR_DISABLED = {0x80909090, 0x20909090};

	public int x, y, width = 20, height = 20;
	public float z = 420;
	public boolean active = true;
	public boolean visible = true;

	@Nullable
	protected ScreenElement icon;
	protected ItemStack item = ItemStack.EMPTY;
	@Nullable
	protected PonderTag tag;
	@Nullable
	protected KeyBinding shortcut;
	@Nullable
	protected Runnable callback;
	protected int background = UIRenderHelper.BACKGROUND_TRANSPARENT;

	protected final LerpedFloat fade = LerpedFloat.linear().startWithValue(1);
	protected final LerpedFloat flash = LerpedFloat.linear().startWithValue(0).chase(0, 0.1f, LerpedFloat.Chaser.EXP);
	protected final LerpedFloat clickAnimation = LerpedFloat.linear().startWithValue(0);
	protected boolean hovered;

	public PonderButton(int x, int y) {
		this.x = x;
		this.y = y;
	}

	public PonderButton showing(ScreenElement icon) {
		this.icon = icon;
		return this;
	}

	public PonderButton showing(ItemStack stack) {
		this.item = stack;
		return this;
	}

	public PonderButton showingTag(PonderTag tag) {
		this.tag = tag;
		return this;
	}

	public PonderButton withShortcut(KeyBinding key) {
		this.shortcut = key;
		return this;
	}

	public PonderButton withCallback(Runnable callback) {
		this.callback = callback;
		return this;
	}

	public PonderButton withBackground(int argb) {
		this.background = argb;
		return this;
	}

	public LerpedFloat fade() {
		return fade;
	}

	public void flash() {
		flash.updateChaseTarget(1);
	}

	public void dim() {
		flash.updateChaseTarget(0);
	}

	public void tick() {
		flash.tickChaser();
		clickAnimation.tickChaser();
	}

	public boolean isVisible() {
		return visible && fade.getValue() >= .1f;
	}

	public boolean isMouseOver(double mX, double mY) {
		if (!active || !isVisible())
			return false;
		float pad = 4;
		return x - pad <= mX && y - pad <= mY && mX < x + pad + width && mY < y + pad + height;
	}

	public boolean isHovered() {
		return hovered;
	}

	public boolean mouseClicked(double mX, double mY, int button) {
		if (button != 0 || !isMouseOver(mX, mY))
			return false;
		press();
		return true;
	}

	public boolean keyPressed(int keyCode) {
		if (shortcut == null || !isVisible() || !active)
			return false;
		if (shortcut.getKeyCode() != keyCode || keyCode == 0)
			return false;
		press();
		return true;
	}

	protected void press() {
		clickAnimation.startWithValue(1).chase(0, .15f, LerpedFloat.Chaser.EXP);
		if (callback != null)
			callback.run();
	}

	public void render(int mouseX, int mouseY, float partialTicks) {
		hovered = isMouseOver(mouseX, mouseY);
		float fadeValue = fade.getValue(partialTicks);
		if (!visible || fadeValue < .1f)
			return;

		int[] colors = !active ? COLOR_DISABLED : hovered ? COLOR_HOVER : COLOR_IDLE;
		int top = colors[0], bottom = colors[1];
		float click = clickAnimation.getValue(partialTicks);
		if (click > 0) {
			top = Color.mix(top, COLOR_CLICK[0], click);
			bottom = Color.mix(bottom, COLOR_CLICK[1], click);
		}
		float flashValue = flash.getValue(partialTicks);
		if (flashValue > .1f) {
			float sin = 0.5f + 0.5f * MathHelper.sin((Minecraft.getMinecraft().player != null
				? Minecraft.getMinecraft().player.ticksExisted : 0) / 10f + partialTicks / 10f);
			sin *= flashValue;
			int nc1 = Color.argb(Math.min(255, Color.alpha(top) + 150), 255, 255, 255);
			int nc2 = Color.argb(Math.min(255, Color.alpha(bottom) + 150), 155, 155, 155);
			top = Color.mix(top, nc1, sin);
			bottom = Color.mix(bottom, nc2, sin);
		}

		GlStateManager.pushMatrix();
		GlStateManager.translate(0, 0, z);
		UIRenderHelper.drawBox(x, y, width, height, 0, background, top, bottom, fadeValue);
		GlStateManager.color(1, 1, 1, fadeValue);
		if (icon != null) {
			GlStateManager.pushMatrix();
			GlStateManager.translate(x + 2, y + 2, 10);
			icon.render(0, 0);
			GlStateManager.popMatrix();
		} else if (!item.isEmpty()) {
			UIRenderHelper.renderItem(item, x - 2, y - 2, 10, 1.5f);
		} else if (tag != null) {
			GlStateManager.pushMatrix();
			GlStateManager.translate(x + 2, y + 2, 10);
			tag.render(0, 0);
			GlStateManager.popMatrix();
		}
		GlStateManager.color(1, 1, 1, 1);

		if (shortcut != null) {
			String key = shortcut.getDisplayName().toLowerCase(Locale.ROOT);
			GlStateManager.pushMatrix();
			GlStateManager.translate(0, 0, 20);
			Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(key,
				x + width / 2f + 8 - Minecraft.getMinecraft().fontRenderer.getStringWidth(key) / 2f, y + height - 6,
				Color.scaleAlphaForText(UIRenderHelper.COLOR_TEXT_DARKER, fadeValue));
			GlStateManager.popMatrix();
		}
		GlStateManager.popMatrix();
	}

	@Nullable
	public PonderTag getTag() {
		return tag;
	}

	public ItemStack getItem() {
		return item;
	}
}
