package com.exiledradio.ponder.api;

/** Something drawable at a GUI position, such as an icon. Only ever called on the client. */
@FunctionalInterface
public interface ScreenElement {
	void render(int x, int y);
}
