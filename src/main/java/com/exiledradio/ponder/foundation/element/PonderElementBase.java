package com.exiledradio.ponder.foundation.element;

import com.exiledradio.ponder.api.element.PonderElement;

public abstract class PonderElementBase implements PonderElement {

	boolean visible = true;

	@Override
	public boolean isVisible() {
		return visible;
	}

	@Override
	public void setVisible(boolean visible) {
		this.visible = visible;
	}
}
