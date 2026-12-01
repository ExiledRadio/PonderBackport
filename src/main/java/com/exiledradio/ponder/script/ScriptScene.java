package com.exiledradio.ponder.script;

import com.exiledradio.ponder.api.element.InputElementBuilder;
import com.exiledradio.ponder.api.scene.DebugInstructions;
import com.exiledradio.ponder.api.scene.EffectInstructions;
import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.api.scene.SceneBuildingUtil;
import com.exiledradio.ponder.api.scene.SpecialInstructions;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

/**
 * The scene object scripts get: SceneBuilder's methods plus PonderJS's shortcuts, taking
 * [x, y, z] arrays and strings wherever the Java API takes game types.
 */
public class ScriptScene {

	private final SceneBuilder scene;
	private final SceneBuildingUtil util;
	private final ScriptWorld world;
	private final ScriptOverlay overlay;

	public ScriptScene(SceneBuilder scene, SceneBuildingUtil util) {
		this.scene = scene;
		this.util = util;
		this.world = new ScriptWorld(scene, util);
		this.overlay = new ScriptOverlay(scene, util);
	}

	/** The Java SceneBuilder, for anything the script layer does not wrap. */
	public SceneBuilder getRaw() {
		return scene;
	}

	public SceneBuildingUtil getUtil() {
		return util;
	}

	public ScriptWorld world() {
		return world;
	}

	public ScriptWorld getWorld() {
		return world;
	}

	public ScriptOverlay overlay() {
		return overlay;
	}

	public ScriptOverlay getOverlay() {
		return overlay;
	}

	public EffectInstructions effects() {
		return scene.effects();
	}

	public EffectInstructions getEffects() {
		return scene.effects();
	}

	public SpecialInstructions special() {
		return scene.special();
	}

	public SpecialInstructions getSpecial() {
		return scene.special();
	}

	public DebugInstructions debug() {
		return scene.debug();
	}

	// ---- SceneBuilder ----

	public void title(String sceneId, String title) {
		scene.title(sceneId, title);
	}

	public void configureBasePlate(int xOffset, int zOffset, int basePlateSize) {
		scene.configureBasePlate(xOffset, zOffset, basePlateSize);
	}

	public void scaleSceneView(double factor) {
		scene.scaleSceneView((float) factor);
	}

	public void removeShadow() {
		scene.removeShadow();
	}

	public void setSceneOffsetY(double yOffset) {
		scene.setSceneOffsetY((float) yOffset);
	}

	public void showBasePlate() {
		scene.showBasePlate();
	}

	public void idle(int ticks) {
		scene.idle(ticks);
	}

	public void idleSeconds(int seconds) {
		scene.idleSeconds(seconds);
	}

	public void markAsFinished() {
		scene.markAsFinished();
	}

	public void setNextUpEnabled(boolean enabled) {
		scene.setNextUpEnabled(enabled);
	}

	public void rotateCameraY(double degrees) {
		scene.rotateCameraY((float) degrees);
	}

	public void addKeyframe() {
		scene.addKeyframe();
	}

	public void addLazyKeyframe() {
		scene.addLazyKeyframe();
	}

	// ---- PonderJS shortcuts ----

	/** Fades in everything above the base plate, up to twice the plate size high. */
	public void showStructure() {
		showStructure(scene.getScene().getBasePlateSize() * 2);
	}

	public void showStructure(int height) {
		int size = scene.getScene().getBasePlateSize();
		BlockPos start = new BlockPos(scene.getScene().getBasePlateOffsetX(), 0, scene.getScene().getBasePlateOffsetZ());
		scene.world().showSection(util.select().cuboid(start, new BlockPos(size - 1, height, size - 1)), EnumFacing.UP);
	}

	public ScriptText text(int duration, String text) {
		return new ScriptText(scene.overlay().showText(duration)).text(text);
	}

	public ScriptText text(int duration, String text, Object position) {
		return new ScriptText(scene.overlay().showText(duration)).text(text).pointAt(position);
	}

	public ScriptText sharedText(int duration, String key) {
		return new ScriptText(scene.overlay().showText(duration)).sharedText(key);
	}

	public ScriptText sharedText(int duration, String key, Object position) {
		return new ScriptText(scene.overlay().showText(duration)).sharedText(key).pointAt(position);
	}

	public InputElementBuilder showControls(int duration, Object position, Object pointing) {
		return scene.overlay().showControls(ScriptValues.vec(position), ScriptValues.pointing(pointing), duration);
	}

	public void playSound(String sound) {
		playSound(sound, 1, 1);
	}

	public void playSound(String sound, double volume) {
		playSound(sound, volume, 1);
	}

	public void playSound(String sound, double volume, double pitch) {
		String id = sound;
		scene.addInstruction(s -> ScriptClientHooks.playSound(id, (float) volume, (float) pitch));
	}
}
