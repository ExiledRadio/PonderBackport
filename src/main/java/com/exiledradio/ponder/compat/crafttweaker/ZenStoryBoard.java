package com.exiledradio.ponder.compat.crafttweaker;

import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;

/** function(scene as mods.ponder.Scene, util as mods.ponder.SceneUtil) { ... } */
@ZenRegister
@ZenClass("mods.ponder.SceneFunction")
@FunctionalInterface
public interface ZenStoryBoard {
	void process(ZenScene scene, ZenSceneUtil util);
}
