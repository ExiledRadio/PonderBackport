package com.exiledradio.ponder.foundation.element;

import com.exiledradio.ponder.api.element.AnimatedOverlayElement;
import com.exiledradio.ponder.util.LerpedFloat;

public abstract class AnimatedOverlayElementBase extends PonderElementBase implements AnimatedOverlayElement {

	protected LerpedFloat fade;

	public AnimatedOverlayElementBase() {
		fade = LerpedFloat.linear().startWithValue(0);
	}

	@Override
	public void setFade(float fade) {
		this.fade.setValue(fade);
	}

	@Override
	public float getFade(float partialTicks) {
		return fade.getValue(partialTicks);
	}
}
