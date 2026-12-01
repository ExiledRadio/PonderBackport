package com.exiledradio.ponder.foundation.render;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureMap;

/** GL state for drawing a scene inside a GUI. */
public final class SceneRenderHelper {

	private static int fadeDepth;

	private SceneRenderHelper() {
	}

	/**
	 * Darkens everything drawn with the lightmap until {@link #popFadeLight()}: scales the lightmap
	 * texture coordinates so full light reads as {@code light} (0-15).
	 */
	public static void pushFadeLight(float light) {
		float k = Math.max(0, Math.min(1, light / 15f));
		GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
		GlStateManager.matrixMode(GL11.GL_TEXTURE);
		GlStateManager.pushMatrix();
		GlStateManager.scale(k, k, 1);
		GlStateManager.matrixMode(GL11.GL_MODELVIEW);
		GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
		fadeDepth++;
	}

	public static void popFadeLight() {
		if (fadeDepth == 0)
			return;
		fadeDepth--;
		GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
		GlStateManager.matrixMode(GL11.GL_TEXTURE);
		GlStateManager.popMatrix();
		GlStateManager.matrixMode(GL11.GL_MODELVIEW);
		GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
	}

	/** Sets up for the scene: depth on, lightmap on, culling off (the scene is mirrored). */
	public static void beginScene() {
		Minecraft mc = Minecraft.getMinecraft();
		GlStateManager.enableDepth();
		GlStateManager.depthFunc(GL11.GL_LEQUAL);
		GlStateManager.depthMask(true);
		GlStateManager.disableCull();
		GlStateManager.enableAlpha();
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1f);
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
			GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
			GlStateManager.DestFactor.ZERO);
		GlStateManager.enableRescaleNormal();
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		GlStateManager.color(1, 1, 1, 1);
		RenderHelper.disableStandardItemLighting();
		mc.entityRenderer.enableLightmap();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
	}

	public static void endScene() {
		Minecraft mc = Minecraft.getMinecraft();
		while (fadeDepth > 0)
			popFadeLight();
		mc.entityRenderer.disableLightmap();
		RenderHelper.disableStandardItemLighting();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.disableRescaleNormal();
		GlStateManager.enableCull();
		GlStateManager.depthMask(true);
		GlStateManager.disableDepth();
		GlStateManager.enableAlpha();
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1f);
		GlStateManager.enableTexture2D();
		GlStateManager.color(1, 1, 1, 1);
	}

	/** Tile entity renderers expect full light and the block atlas bound. */
	public static void prepareTileEntityState() {
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		RenderHelper.enableStandardItemLighting();
		GlStateManager.color(1, 1, 1, 1);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
	}

	public static void restoreAfterTileEntities() {
		RenderHelper.disableStandardItemLighting();
		GlStateManager.disableCull();
		GlStateManager.enableBlend();
		GlStateManager.enableAlpha();
		GlStateManager.color(1, 1, 1, 1);
		GlStateManager.depthMask(true);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
	}
}
