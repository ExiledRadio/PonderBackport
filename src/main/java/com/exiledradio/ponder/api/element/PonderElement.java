package com.exiledradio.ponder.api.element;

import com.exiledradio.ponder.foundation.PonderScene;

public interface PonderElement {

	default void whileSkipping(PonderScene scene) {
	}

	default void tick(PonderScene scene) {
	}

	default void reset(PonderScene scene) {
	}

	boolean isVisible();

	void setVisible(boolean visible);
}
