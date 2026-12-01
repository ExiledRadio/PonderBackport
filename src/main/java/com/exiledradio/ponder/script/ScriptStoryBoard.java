package com.exiledradio.ponder.script;

import com.exiledradio.ponder.api.scene.SceneBuildingUtil;

/**
 * A script scene's program. Groovy closures {@code { scene, util -> ... }} and ZenScript functions
 * {@code function(scene as Scene, util as SceneUtil) {...}} become this.
 */
@FunctionalInterface
public interface ScriptStoryBoard {
	void program(ScriptScene scene, SceneBuildingUtil util);
}
