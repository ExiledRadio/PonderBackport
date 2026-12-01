package com.exiledradio.ponder.api.element;

import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.ui.PonderUI;

public interface AnimatedOverlayElement extends PonderOverlayElement {

	void setFade(float fade);

	float getFade(float partialTicks);

	@Override
	default void render(PonderScene scene, PonderUI screen, float partialTicks) {
		render(scene, screen, partialTicks, getFade(partialTicks));
	}

	void render(PonderScene scene, PonderUI screen, float partialTicks, float fade);
}
