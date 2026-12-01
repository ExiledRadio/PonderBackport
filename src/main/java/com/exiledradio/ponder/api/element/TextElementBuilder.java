package com.exiledradio.ponder.api.element;

import com.exiledradio.ponder.api.PonderPalette;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;

public interface TextElementBuilder {

	TextElementBuilder colored(PonderPalette color);

	/** Draws a line from the text box to this point in the scene. */
	TextElementBuilder pointAt(Vec3d vec);

	/** Not attached to the scene; {@code y} is pixels below the default line. */
	TextElementBuilder independent(int y);

	default TextElementBuilder independent() {
		return independent(0);
	}

	/** English text; translations go in lang files under the generated key. */
	TextElementBuilder text(String defaultText);

	TextElementBuilder text(String defaultText, Object... params);

	TextElementBuilder sharedText(ResourceLocation key);

	TextElementBuilder sharedText(ResourceLocation key, Object... params);

	TextElementBuilder sharedText(String key);

	TextElementBuilder sharedText(String key, Object... params);

	TextElementBuilder placeNearTarget();

	TextElementBuilder attachKeyFrame();
}
