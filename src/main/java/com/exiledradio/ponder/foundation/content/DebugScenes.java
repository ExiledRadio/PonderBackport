package com.exiledradio.ponder.foundation.content;

import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.api.scene.SceneBuildingUtil;

public final class DebugScenes {

	private DebugScenes() {
	}

	public static void empty(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("debug_empty", "Missing Content");
		scene.showBasePlate();
		scene.idle(5);
		scene.overlay().showText(1000).independent(10)
			.text("Oh no, it looks like there are no scenes for this item yet.");
		scene.idle(40);
		scene.markAsFinished();
	}
}
