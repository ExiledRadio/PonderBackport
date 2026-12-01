package com.exiledradio.ponder.foundation.render;

import java.util.EnumMap;
import java.util.Map;

import org.lwjgl.opengl.GL11;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.api.scene.Selection;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.ForgeHooksClient;

/** Compiles a section's blocks into one display list per render layer. */
public final class SectionBuffers {

	private SectionBuffers() {
	}

	public static final class Buffer {
		private int list;

		Buffer(int list) {
			this.list = list;
		}

		public void delete() {
			if (list > 0) {
				GLAllocation.deleteDisplayLists(list);
				list = 0;
			}
		}
	}

	/** The world must be masked to the section. */
	public static Map<BlockRenderLayer, Buffer> build(PonderLevel world, Selection section) {
		Map<BlockRenderLayer, Buffer> result = new EnumMap<>(BlockRenderLayer.class);
		BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		for (BlockRenderLayer layer : BlockRenderLayer.values()) {
			int list = GLAllocation.generateDisplayLists(1);
			GlStateManager.glNewList(list, GL11.GL_COMPILE);
			buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
			ForgeHooksClient.setRenderLayer(layer);
			boolean any = false;
			for (BlockPos pos : section) {
				IBlockState state = world.getBlockState(pos);
				if (state.getRenderType() == EnumBlockRenderType.INVISIBLE)
					continue;
				if (!state.getBlock().canRenderInLayer(state, layer))
					continue;
				try {
					any |= dispatcher.renderBlock(state, pos, world, buffer);
				} catch (Exception e) {
					Ponder.LOGGER.error("Block {} could not be rendered in a Ponder scene", state, e);
				}
			}
			ForgeHooksClient.setRenderLayer(null);
			tessellator.draw();
			GlStateManager.glEndList();
			if (any)
				result.put(layer, new Buffer(list));
			else
				GLAllocation.deleteDisplayLists(list);
		}
		return result;
	}

	public static void draw(Buffer buffer, BlockRenderLayer layer) {
		if (buffer.list <= 0)
			return;
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		switch (layer) {
			case SOLID:
				GlStateManager.disableAlpha();
				GlStateManager.disableBlend();
				break;
			case CUTOUT_MIPPED:
			case CUTOUT:
				GlStateManager.enableAlpha();
				GlStateManager.alphaFunc(GL11.GL_GREATER, 0.5f);
				GlStateManager.disableBlend();
				break;
			case TRANSLUCENT:
				GlStateManager.enableAlpha();
				GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1f);
				GlStateManager.enableBlend();
				GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
					GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
					GlStateManager.DestFactor.ZERO);
				GlStateManager.depthMask(false);
				break;
		}
		GlStateManager.callList(buffer.list);
		GlStateManager.depthMask(true);
		GlStateManager.enableBlend();
		GlStateManager.enableAlpha();
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1f);
	}

	public static void renderBreaking(PonderLevel world, Selection section, Map<BlockPos, Integer> progress) {
		Minecraft mc = Minecraft.getMinecraft();
		TextureMap atlas = mc.getTextureMapBlocks();
		BlockRendererDispatcher dispatcher = mc.getBlockRendererDispatcher();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();
		mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.SRC_COLOR,
			GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		GlStateManager.enableBlend();
		GlStateManager.color(1, 1, 1, .5f);
		GlStateManager.doPolygonOffset(-3.0F, -3.0F);
		GlStateManager.enablePolygonOffset();
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
		GlStateManager.enableAlpha();
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
		buffer.noColor();
		for (Map.Entry<BlockPos, Integer> entry : progress.entrySet()) {
			BlockPos pos = entry.getKey();
			if (!section.test(pos))
				continue;
			TextureAtlasSprite sprite = atlas.getAtlasSprite("minecraft:blocks/destroy_stage_"
				+ Math.max(0, Math.min(9, entry.getValue())));
			dispatcher.renderBlockDamage(world.getBlockState(pos), pos, sprite, world);
		}
		tessellator.draw();
		GlStateManager.doPolygonOffset(0.0F, 0.0F);
		GlStateManager.disablePolygonOffset();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
			GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
			GlStateManager.DestFactor.ZERO);
		GlStateManager.color(1, 1, 1, 1);
	}
}
