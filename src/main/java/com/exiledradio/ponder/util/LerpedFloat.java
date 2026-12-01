package com.exiledradio.ponder.util;

/** A float that animates towards a target each tick and interpolates between ticks (catnip's LerpedFloat). */
public class LerpedFloat {

	protected final Interpolator interpolator;
	protected float previousValue;
	protected float value;
	protected Chaser chaseFunction;
	protected float chaseTarget;
	protected float chaseSpeed;
	protected boolean angularChase;

	public LerpedFloat(Interpolator interpolator) {
		this.interpolator = interpolator;
		startWithValue(0);
	}

	public static LerpedFloat linear() {
		return new LerpedFloat((p, c, t) -> (float) (c + (t - c) * p));
	}

	public static LerpedFloat angular() {
		LerpedFloat f = new LerpedFloat((p, c, t) -> (float) (c + AngleHelper.getShortestAngleDiff(c, t) * p));
		f.angularChase = true;
		return f;
	}

	public LerpedFloat startWithValue(double value) {
		float f = (float) value;
		previousValue = f;
		chaseTarget = f;
		this.value = f;
		return this;
	}

	public LerpedFloat chase(double value, double speed, Chaser chaseFunction) {
		updateChaseTarget((float) value);
		this.chaseSpeed = (float) speed;
		this.chaseFunction = chaseFunction;
		return this;
	}

	public LerpedFloat chaseTimed(double value, int ticks) {
		double diff = value - this.value;
		return chase(value, Math.abs(diff / ticks), Chaser.LINEAR);
	}

	public LerpedFloat disableSmartAngleChasing() {
		angularChase = false;
		return this;
	}

	public void updateChaseTarget(float target) {
		if (angularChase)
			target = value + AngleHelper.getShortestAngleDiff(value, target);
		chaseTarget = target;
	}

	public void tickChaser() {
		previousValue = value;
		if (chaseFunction == null)
			return;
		if (Math.abs(value - chaseTarget) < 1e-5f) {
			value = chaseTarget;
			return;
		}
		value = chaseFunction.chase(value, chaseSpeed, chaseTarget);
	}

	public void setValueNoUpdate(double value) {
		this.value = (float) value;
	}

	public void setValue(double value) {
		previousValue = this.value;
		this.value = (float) value;
	}

	public float getValue() {
		return getValue(1);
	}

	public float getValue(float partialTicks) {
		return interpolator.interpolate(partialTicks, previousValue, value);
	}

	public boolean settled() {
		return Math.abs(previousValue - value) < 1e-5f
			&& (chaseFunction == null || Math.abs(value - chaseTarget) < 1e-5f);
	}

	public float getChaseTarget() {
		return chaseTarget;
	}

	@FunctionalInterface
	public interface Interpolator {
		float interpolate(double progress, double current, double target);
	}

	@FunctionalInterface
	public interface Chaser {
		Chaser IDLE = (c, s, t) -> (float) c;
		Chaser EXP = exp(Double.MAX_VALUE);
		Chaser LINEAR = (c, s, t) -> (float) (c + clamp(t - c, -s, s));

		static Chaser exp(double maxEffectiveSpeed) {
			return (c, s, t) -> (float) (c + clamp((t - c) * s, -maxEffectiveSpeed, maxEffectiveSpeed));
		}

		static double clamp(double v, double min, double max) {
			return v < min ? min : v > max ? max : v;
		}

		float chase(double current, double speed, double target);
	}
}
