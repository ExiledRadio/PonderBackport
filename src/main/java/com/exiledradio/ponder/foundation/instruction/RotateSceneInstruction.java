package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.util.LerpedFloat;

public class RotateSceneInstruction extends PonderInstruction {

	private final float xRot;
	private final float yRot;
	private final boolean relative;

	public RotateSceneInstruction(float xRot, float yRot, boolean relative) {
		this.xRot = xRot;
		this.yRot = yRot;
		this.relative = relative;
	}

	@Override
	public boolean isComplete() {
		return true;
	}

	@Override
	public void tick(PonderScene scene) {
		PonderScene.SceneTransform transform = scene.getTransform();
		float targetX = relative ? transform.xRotation.getChaseTarget() + xRot : xRot;
		float targetY = relative ? transform.yRotation.getChaseTarget() + yRot : yRot;
		transform.xRotation.chase(targetX, .1f, LerpedFloat.Chaser.EXP);
		transform.yRotation.chase(targetY, .1f, LerpedFloat.Chaser.EXP);
	}
}
