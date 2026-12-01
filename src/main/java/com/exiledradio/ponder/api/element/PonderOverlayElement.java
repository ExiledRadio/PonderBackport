package com.exiledradio.ponder.api.element;

import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.ui.PonderUI;

/** Drawn over the scene, in screen space. */
public interface PonderOverlayElement extends PonderElement {

	void render(PonderScene scene, PonderUI screen, float partialTicks);
}
