package com.exiledradio.ponder.api.scene;

import java.util.function.Consumer;

import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.instruction.PonderInstruction;

/** Enqueues instructions onto a scene's timeline. Same methods as modern Ponder's SceneBuilder. */
public interface SceneBuilder {

	/** Text, outlines, input hints and other things drawn over the scene. */
	OverlayInstructions overlay();

	/** Show, hide, move and change parts of the schematic. */
	WorldInstructions world();

	/** Tools for debugging scenes. */
	DebugInstructions debug();

	/** Particles and indicators. */
	EffectInstructions effects();

	/** Everything else: point of interest, parrots, minecarts. */
	SpecialInstructions special();

	PonderScene getScene();

	/**
	 * The scene's id (unique within your namespace, used as the translation key prefix) and its
	 * English title.
	 */
	void title(String sceneId, String title);

	/**
	 * Which part of the schematic is the base plate.
	 *
	 * @param xOffset       blocks between the schematic's west edge and the plate
	 * @param zOffset       blocks between the schematic's north edge and the plate
	 * @param basePlateSize side length of the (square) plate
	 */
	void configureBasePlate(int xOffset, int zOffset, int basePlateSize);

	/** Above 1 makes the scene larger, below 1 smaller. */
	void scaleSceneView(float factor);

	/** No shadow under the base plate. */
	void removeShadow();

	/** Above 0 moves the scene up. */
	void setSceneOffsetY(float yOffset);

	/** Fades in the base plate layer. */
	void showBasePlate();

	void addInstruction(PonderInstruction instruction);

	void addInstruction(Consumer<PonderScene> callback);

	/** Waits before the next instructions run. Running animations carry on. */
	void idle(int ticks);

	void idleSeconds(int seconds);

	/** Marks the scene finished now instead of at the end of the storyboard. */
	void markAsFinished();

	/** Whether the "Up Next" popup shows when this scene finishes. */
	void setNextUpEnabled(boolean isEnabled);

	/** Turns the camera around the vertical axis. */
	void rotateCameraY(float degrees);

	/** A keyframe on the progress bar at the end of the last idle. */
	void addKeyframe();

	/** A keyframe a few ticks after the last idle. */
	void addLazyKeyframe();
}
