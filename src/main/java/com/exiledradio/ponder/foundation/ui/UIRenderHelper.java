package com.exiledradio.ponder.foundation.ui;

import org.lwjgl.opengl.GL11;

import com.exiledradio.ponder.util.Color;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;

/** 2D drawing in the style of Ponder: gradient boxes, streaks, breadcrumb arrows, items. */
public final class UIRenderHelper {

	public static final int COLOR_TEXT = 0xffeeeeee;
	public static final int COLOR_TEXT_DARKER = 0xffa3a3a3;
	public static final int COLOR_TEXT_ACCENT = 0xffddeeff;
	public static final int COLOR_TEXT_STRONG_ACCENT = 0xff8ab6d6;
	public static final int COLOR_STREAK = 0xff101010;
	public static final int[] COLOR_NAV_ARROW = {0xa0ffffff, 0x10ffffff};

	public static final int BACKGROUND_FLAT = 0xff000000;
	public static final int BACKGROUND_TRANSPARENT = 0xdd000000;
	public static final int VANILLA_BACKGROUND = 0xf0100010;
	public static final int[] VANILLA_BORDER = {0x505000ff, 0x5028007f};

	private UIRenderHelper() {
	}

	/** A vertical gradient rectangle at z. */
	public static void drawGradientRect(double z, double left, double top, double right, double bottom, int startColor,
		int endColor) {
		GlStateManager.disableTexture2D();
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
			GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
			GlStateManager.DestFactor.ZERO);
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder b = tessellator.getBuffer();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		b.pos(right, top, z).color(Color.red(startColor), Color.green(startColor), Color.blue(startColor),
			Color.alpha(startColor)).endVertex();
		b.pos(left, top, z).color(Color.red(startColor), Color.green(startColor), Color.blue(startColor),
			Color.alpha(startColor)).endVertex();
		b.pos(left, bottom, z).color(Color.red(endColor), Color.green(endColor), Color.blue(endColor),
			Color.alpha(endColor)).endVertex();
		b.pos(right, bottom, z).color(Color.red(endColor), Color.green(endColor), Color.blue(endColor),
			Color.alpha(endColor)).endVertex();
		tessellator.draw();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.enableAlpha();
		GlStateManager.enableTexture2D();
	}

	/** A horizontal gradient rectangle at z. */
	public static void drawHorizontalGradientRect(double z, double left, double top, double right, double bottom,
		int leftColor, int rightColor) {
		GlStateManager.disableTexture2D();
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder b = tessellator.getBuffer();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		b.pos(right, top, z).color(Color.red(rightColor), Color.green(rightColor), Color.blue(rightColor),
			Color.alpha(rightColor)).endVertex();
		b.pos(left, top, z).color(Color.red(leftColor), Color.green(leftColor), Color.blue(leftColor),
			Color.alpha(leftColor)).endVertex();
		b.pos(left, bottom, z).color(Color.red(leftColor), Color.green(leftColor), Color.blue(leftColor),
			Color.alpha(leftColor)).endVertex();
		b.pos(right, bottom, z).color(Color.red(rightColor), Color.green(rightColor), Color.blue(rightColor),
			Color.alpha(rightColor)).endVertex();
		tessellator.draw();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.enableAlpha();
		GlStateManager.enableTexture2D();
	}

	/**
	 * The Ponder box: a background with a 1px gradient border, the vanilla tooltip shape, with 2px
	 * between the content area (x, y, w, h) and the border.
	 */
	public static void drawBox(double x, double y, double w, double h, double z, int background, int borderTop,
		int borderBottom, float alpha) {
		int f = 2;
		int c1 = Color.scaleAlpha(background, alpha);
		int c2 = Color.scaleAlpha(borderTop, alpha);
		int c3 = Color.scaleAlpha(borderBottom, alpha);
		drawGradientRect(z, x - f - 1, y - f - 2, x + f + 1 + w, y - f - 1, c1, c1);
		drawGradientRect(z, x - f - 2, y - f - 1, x - f - 1, y + f + 1 + h, c1, c1);
		drawGradientRect(z, x - f - 1, y + f + 1 + h, x + f + 1 + w, y + f + 2 + h, c1, c1);
		drawGradientRect(z, x + f + 1 + w, y - f - 1, x + f + 2 + w, y + f + 1 + h, c1, c1);
		drawGradientRect(z, x - f - 1, y - f - 1, x + f + 1 + w, y + f + 1 + h, c1, c1);
		drawGradientRect(z, x - f - 1, y - f - 1, x + f + 1 + w, y - f, c2, c2);
		drawGradientRect(z, x - f - 1, y - f, x - f, y + f + h, c2, c3);
		drawGradientRect(z, x + f + w, y - f, x + f + 1 + w, y + f + h, c2, c3);
		drawGradientRect(z, x - f - 1, y + f + h, x + f + 1 + w, y + f + 1 + h, c3, c3);
	}

	/** A dark streak fading out to the right, as behind Ponder titles. */
	public static void streak(double x, double y, int breadth, int length) {
		streak(x, y, breadth, length, COLOR_STREAK);
	}

	public static void streak(double x, double y, int breadth, int length, int color) {
		int c1 = Color.scaleAlpha(color, 0.625f);
		int c2 = Color.scaleAlpha(color, 0.5f);
		int c3 = Color.scaleAlpha(color, 0.0625f);
		int c4 = Color.scaleAlpha(color, 0f);
		double split1 = .5, split2 = .75;
		double half = breadth / 2.0;
		drawHorizontalGradientRect(0, x, y - half, x + split1 * length, y + half, c1, c2);
		drawHorizontalGradientRect(0, x + split1 * length, y - half, x + split2 * length, y + half, c2, c3);
		drawHorizontalGradientRect(0, x + split2 * length, y - half, x + length, y + half, c3, c4);
	}

	/** A chevron-shaped breadcrumb band; positive width points left. */
	public static void breadcrumbArrow(double x, double y, double z, double width, double height, double indent,
		int c1, int c2) {
		double x0 = x - indent, x1 = x0 + indent, x2 = x0 + width, x3 = x0 + indent + width;
		double y0 = y, y1 = y + height / 2, y2 = y + height;
		double aIndent = Math.abs(indent), aWidth = Math.abs(width);
		int fc1 = c1;
		int fc2 = Color.mix(c1, c2, (float) (aIndent / (aWidth + 2 * aIndent)));
		int fc3 = Color.mix(c1, c2, (float) ((aIndent + aWidth) / (aWidth + 2 * aIndent)));
		int fc4 = c2;

		GlStateManager.disableTexture2D();
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.disableCull();
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder b = tessellator.getBuffer();
		b.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
		tri(b, x0, y1, z, fc1, x1, y0, z, fc2, x1, y2, z, fc2);
		tri(b, x1, y0, z, fc2, x2, y0, z, fc3, x1, y2, z, fc2);
		tri(b, x2, y0, z, fc3, x2, y2, z, fc3, x1, y2, z, fc2);
		tri(b, x2, y0, z, fc3, x3, y0, z, fc4, x2, y1, z, fc3);
		tri(b, x2, y1, z, fc3, x3, y2, z, fc4, x2, y2, z, fc3);
		tessellator.draw();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.enableCull();
		GlStateManager.enableAlpha();
		GlStateManager.enableTexture2D();
	}

	private static void tri(BufferBuilder b, double xa, double ya, double za, int ca, double xb, double yb, double zb,
		int cb, double xc, double yc, double zc, int cc) {
		b.pos(xa, ya, za).color(Color.red(ca), Color.green(ca), Color.blue(ca), Color.alpha(ca)).endVertex();
		b.pos(xb, yb, zb).color(Color.red(cb), Color.green(cb), Color.blue(cb), Color.alpha(cb)).endVertex();
		b.pos(xc, yc, zc).color(Color.red(cc), Color.green(cc), Color.blue(cc), Color.alpha(cc)).endVertex();
	}

	/** Draws an item at (x, y) scaled; (x, y) is the top-left of the scaled 16x16 icon. */
	public static void renderItem(ItemStack stack, double x, double y, double z, float scale) {
		if (stack.isEmpty())
			return;
		Minecraft mc = Minecraft.getMinecraft();
		GlStateManager.pushMatrix();
		GlStateManager.translate(x, y, z);
		GlStateManager.scale(scale, scale, scale);
		GlStateManager.enableDepth();
		RenderHelper.enableGUIStandardItemLighting();
		float prevZ = mc.getRenderItem().zLevel;
		mc.getRenderItem().zLevel = 0;
		mc.getRenderItem().renderItemAndEffectIntoGUI(stack, 0, 0);
		mc.getRenderItem().zLevel = prevZ;
		RenderHelper.disableStandardItemLighting();
		GlStateManager.disableDepth();
		GlStateManager.popMatrix();
		GlStateManager.enableBlend();
		GlStateManager.color(1, 1, 1, 1);
	}
}
