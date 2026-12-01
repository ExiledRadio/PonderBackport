package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.script.ScriptText;

import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.ponder.SceneText")
public class ZenText {

	private final ScriptText text;

	ZenText(ScriptText text) {
		this.text = text;
	}

	@ZenMethod
	public ZenText text(String value) {
		text.text(value);
		return this;
	}

	@ZenMethod
	public ZenText sharedText(String key) {
		text.sharedText(key);
		return this;
	}

	@ZenMethod
	public ZenText colored(String color) {
		text.colored(color);
		return this;
	}

	@ZenMethod
	public ZenText pointAt(double[] position) {
		text.pointAt(position);
		return this;
	}

	@ZenMethod
	public ZenText independent(@Optional int y) {
		text.independent(y);
		return this;
	}

	@ZenMethod
	public ZenText placeNearTarget() {
		text.placeNearTarget();
		return this;
	}

	@ZenMethod
	public ZenText attachKeyFrame() {
		text.attachKeyFrame();
		return this;
	}
}
