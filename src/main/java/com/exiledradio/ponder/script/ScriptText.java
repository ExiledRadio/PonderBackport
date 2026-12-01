package com.exiledradio.ponder.script;

import com.exiledradio.ponder.api.element.TextElementBuilder;

/** A text builder that also takes color names and [x, y, z] targets. */
public class ScriptText {

	private final TextElementBuilder builder;

	ScriptText(TextElementBuilder builder) {
		this.builder = builder;
	}

	public ScriptText text(String text) {
		builder.text(text);
		return this;
	}

	public ScriptText text(String text, Object... params) {
		builder.text(text, params);
		return this;
	}

	public ScriptText sharedText(String key) {
		builder.sharedText(ScriptValues.id(key));
		return this;
	}

	public ScriptText colored(Object color) {
		builder.colored(ScriptValues.palette(color));
		return this;
	}

	public ScriptText pointAt(Object position) {
		builder.pointAt(ScriptValues.vec(position));
		return this;
	}

	public ScriptText independent() {
		builder.independent();
		return this;
	}

	public ScriptText independent(int y) {
		builder.independent(y);
		return this;
	}

	public ScriptText placeNearTarget() {
		builder.placeNearTarget();
		return this;
	}

	public ScriptText attachKeyFrame() {
		builder.attachKeyFrame();
		return this;
	}
}
