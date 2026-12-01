package com.exiledradio.ponder.foundation.element;

import com.exiledradio.ponder.api.element.AnimatedSceneElement;
import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.util.LerpedFloat;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.Vec3d;

public abstract class AnimatedSceneElementBase extends PonderElementBase implements AnimatedSceneElement {

	protected Vec3d fadeVec;
	protected LerpedFloat fade;

	public AnimatedSceneElementBase() {
		fade = LerpedFloat.linear().startWithValue(0);
	}

	@Override
	public void forceApplyFade(float fade) {
		this.fade.startWithValue(fade);
	}

	@Override
	public void setFade(float fade) {
		this.fade.setValue(fade);
	}

	@Override
	public void setFadeVec(Vec3d fadeVec) {
		this.fadeVec = fadeVec;
	}

	@Override
	public final void renderFirst(PonderLevel world, float pt) {
		GlStateManager.pushMatrix();
		float currentFade = applyFade(pt);
		renderFirst(world, currentFade, pt);
		GlStateManager.popMatrix();
	}

	@Override
	public final void renderLayer(PonderLevel world, BlockRenderLayer layer, float pt) {
		GlStateManager.pushMatrix();
		float currentFade = applyFade(pt);
		renderLayer(world, layer, currentFade, pt);
		GlStateManager.popMatrix();
	}

	@Override
	public final void renderLast(PonderLevel world, float pt) {
		GlStateManager.pushMatrix();
		float currentFade = applyFade(pt);
		renderLast(world, currentFade, pt);
		GlStateManager.popMatrix();
	}

	protected float applyFade(float pt) {
		float currentFade = fade.getValue(pt);
		if (fadeVec != null) {
			Vec3d scaled = fadeVec.scale(-1 + currentFade);
			GlStateManager.translate(scaled.x, scaled.y, scaled.z);
		}
		return currentFade;
	}

	protected void renderLayer(PonderLevel world, BlockRenderLayer layer, float fade, float pt) {
	}

	protected void renderFirst(PonderLevel world, float fade, float pt) {
	}

	protected void renderLast(PonderLevel world, float fade, float pt) {
	}

	/** Block light level for a fade value: 5 when faded out, 15 when fully in. */
	protected static float lightFromFade(float fade) {
		return fade >= 1 ? 15 : 5 + 10 * fade;
	}
}
