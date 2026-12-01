package com.exiledradio.ponder.api.element;

import com.exiledradio.ponder.api.level.PonderLevel;

import net.minecraft.util.BlockRenderLayer;

/** Drawn inside the scene, in scene space (one unit per block). */
public interface PonderSceneElement extends PonderElement {

	void renderFirst(PonderLevel world, float pt);

	void renderLayer(PonderLevel world, BlockRenderLayer layer, float pt);

	void renderLast(PonderLevel world, float pt);
}
