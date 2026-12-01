package com.exiledradio.ponder.script;

import com.exiledradio.ponder.api.element.InputElementBuilder;
import com.exiledradio.ponder.api.element.TextElementBuilder;
import com.exiledradio.ponder.api.scene.OverlayInstructions;
import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.api.scene.SceneBuildingUtil;

/** overlay() for scripts. Colors may be names: "red", "green", "blue", "input", "output"... */
public class ScriptOverlay {

	private final SceneBuilder scene;
	private final SceneBuildingUtil util;

	ScriptOverlay(SceneBuilder scene, SceneBuildingUtil util) {
		this.scene = scene;
		this.util = util;
	}

	private OverlayInstructions o() {
		return scene.overlay();
	}

	public OverlayInstructions getRaw() {
		return scene.overlay();
	}

	public ScriptText showText(int duration) {
		return new ScriptText(o().showText(duration));
	}

	public ScriptText showOutlineWithText(Object selection, int duration) {
		return new ScriptText(o().showOutlineWithText(ScriptValues.selection(selection, util), duration));
	}

	public InputElementBuilder showControls(Object position, Object pointing, int duration) {
		return o().showControls(ScriptValues.vec(position), ScriptValues.pointing(pointing), duration);
	}

	public void showOutline(Object color, Object slot, Object selection, int duration) {
		o().showOutline(ScriptValues.palette(color), slot, ScriptValues.selection(selection, util), duration);
	}

	public void chaseBoundingBoxOutline(Object color, Object slot, Object box, int duration) {
		o().chaseBoundingBoxOutline(ScriptValues.palette(color), slot, ScriptValues.box(box), duration);
	}

	public void showLine(Object color, Object start, Object end, int duration) {
		o().showLine(ScriptValues.palette(color), ScriptValues.vec(start), ScriptValues.vec(end), duration);
	}

	public void showBigLine(Object color, Object start, Object end, int duration) {
		o().showBigLine(ScriptValues.palette(color), ScriptValues.vec(start), ScriptValues.vec(end), duration);
	}

	public void showCenteredScrollInput(Object pos, Object side, int duration) {
		o().showCenteredScrollInput(ScriptValues.pos(pos), ScriptValues.facing(side), duration);
	}

	public void showScrollInput(Object location, Object side, int duration) {
		o().showScrollInput(ScriptValues.vec(location), ScriptValues.facing(side), duration);
	}

	public void showRepeaterScrollInput(Object pos, int duration) {
		o().showRepeaterScrollInput(ScriptValues.pos(pos), duration);
	}

	public void showFilterSlotInput(Object location, int duration) {
		o().showFilterSlotInput(ScriptValues.vec(location), duration);
	}

	public void showFilterSlotInput(Object location, Object side, int duration) {
		o().showFilterSlotInput(ScriptValues.vec(location), ScriptValues.facing(side), duration);
	}
}
