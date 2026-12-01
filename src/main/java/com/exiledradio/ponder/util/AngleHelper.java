package com.exiledradio.ponder.util;

public final class AngleHelper {

	private AngleHelper() {
	}

	public static float getShortestAngleDiff(double current, double target) {
		current = current % 360;
		target = target % 360;
		return (float) (((((target - current) % 360) + 540) % 360) - 180);
	}
}
