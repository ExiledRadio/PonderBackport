package com.exiledradio.ponder.api.element;

import java.util.UUID;

/** A handle to an element that only exists once the scene runs the instruction that creates it. */
public interface ElementLink<T extends PonderElement> {

	UUID getId();

	T cast(PonderElement e);
}
