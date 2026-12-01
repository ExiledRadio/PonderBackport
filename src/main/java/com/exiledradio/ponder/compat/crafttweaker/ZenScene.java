package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.script.ScriptScene;
import com.exiledradio.ponder.script.ScriptValues;

import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenGetter;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.ponder.Scene")
public class ZenScene {

	private final ScriptScene scene;
	private final SceneBuilder raw;

	ZenScene(ScriptScene scene) {
		this.scene = scene;
		this.raw = scene.getRaw();
	}

	@ZenGetter("world")
	public ZenWorld world() {
		return new ZenWorld(scene.world());
	}

	@ZenGetter("overlay")
	public ZenOverlay overlay() {
		return new ZenOverlay(scene.overlay());
	}

	@ZenMethod
	public void title(String sceneId, String title) {
		scene.title(sceneId, title);
	}

	@ZenMethod
	public void configureBasePlate(int xOffset, int zOffset, int basePlateSize) {
		scene.configureBasePlate(xOffset, zOffset, basePlateSize);
	}

	@ZenMethod
	public void scaleSceneView(double factor) {
		scene.scaleSceneView(factor);
	}

	@ZenMethod
	public void removeShadow() {
		scene.removeShadow();
	}

	@ZenMethod
	public void setSceneOffsetY(double yOffset) {
		scene.setSceneOffsetY(yOffset);
	}

	@ZenMethod
	public void showBasePlate() {
		scene.showBasePlate();
	}

	@ZenMethod
	public void showStructure(@Optional(valueLong = -1) int height) {
		if (height < 0)
			scene.showStructure();
		else
			scene.showStructure(height);
	}

	@ZenMethod
	public void idle(int ticks) {
		scene.idle(ticks);
	}

	@ZenMethod
	public void idleSeconds(int seconds) {
		scene.idleSeconds(seconds);
	}

	@ZenMethod
	public void markAsFinished() {
		scene.markAsFinished();
	}

	@ZenMethod
	public void setNextUpEnabled(boolean enabled) {
		scene.setNextUpEnabled(enabled);
	}

	@ZenMethod
	public void rotateCameraY(double degrees) {
		scene.rotateCameraY(degrees);
	}

	@ZenMethod
	public void addKeyframe() {
		scene.addKeyframe();
	}

	@ZenMethod
	public void addLazyKeyframe() {
		scene.addLazyKeyframe();
	}

	@ZenMethod
	public ZenText text(int duration, String text, @Optional double[] position) {
		return new ZenText(position == null ? scene.text(duration, text) : scene.text(duration, text, position));
	}

	@ZenMethod
	public ZenText sharedText(int duration, String key, @Optional double[] position) {
		return new ZenText(position == null ? scene.sharedText(duration, key) : scene.sharedText(duration, key, position));
	}

	@ZenMethod
	public ZenInput showControls(int duration, double[] position, String pointing) {
		return new ZenInput(scene.showControls(duration, position, pointing));
	}

	@ZenMethod
	public void playSound(String sound, @Optional(valueDouble = 1) double volume, @Optional(valueDouble = 1) double pitch) {
		scene.playSound(sound, volume, pitch);
	}

	@ZenMethod
	public void indicateRedstone(int[] pos) {
		raw.effects().indicateRedstone(ScriptValues.pos(pos));
	}

	@ZenMethod
	public void indicateSuccess(int[] pos) {
		raw.effects().indicateSuccess(ScriptValues.pos(pos));
	}

	@ZenMethod
	public void movePointOfInterest(double[] location) {
		raw.special().movePointOfInterest(ScriptValues.vec(location));
	}
}
