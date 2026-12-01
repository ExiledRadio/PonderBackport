package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.script.ScriptPonder;

import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.ponder.PonderBuilder")
public class ZenPonderBuilder {

	private final ScriptPonder.Builder builder;

	ZenPonderBuilder(ScriptPonder.Builder builder) {
		this.builder = builder;
	}

	@ZenMethod
	public ZenPonderBuilder tag(String... tags) {
		builder.tag((Object[]) tags);
		return this;
	}

	@ZenMethod
	public ZenPonderBuilder scene(String id, String title, ZenStoryBoard storyBoard) {
		builder.scene(id, title, (scene, util) -> storyBoard.process(new ZenScene(scene), new ZenSceneUtil(util)));
		ScriptPonder.apply();
		return this;
	}

	@ZenMethod
	public ZenPonderBuilder scene(String id, String title, String schematic, ZenStoryBoard storyBoard) {
		builder.scene(id, title, schematic,
			(scene, util) -> storyBoard.process(new ZenScene(scene), new ZenSceneUtil(util)));
		ScriptPonder.apply();
		return this;
	}
}
