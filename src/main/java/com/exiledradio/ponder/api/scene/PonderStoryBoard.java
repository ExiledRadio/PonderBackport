package com.exiledradio.ponder.api.scene;

/**
 * A scene's program: everything it does, in order. Called each time the scene is compiled, which
 * happens on the client whenever its Ponder screen opens.
 */
@FunctionalInterface
public interface PonderStoryBoard {
	void program(SceneBuilder scene, SceneBuildingUtil util);
}
