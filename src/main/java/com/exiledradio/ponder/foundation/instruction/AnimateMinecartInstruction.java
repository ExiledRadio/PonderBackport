package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.api.element.MinecartElement;

import net.minecraft.util.math.Vec3d;

public class AnimateMinecartInstruction extends AnimateElementInstruction<MinecartElement> {

	public static AnimateMinecartInstruction rotate(ElementLink<MinecartElement> link, float rotation, int ticks) {
		return new AnimateMinecartInstruction(link, new Vec3d(0, rotation, 0), ticks,
			(c, v) -> c.setRotation((float) v.y, ticks == 0), MinecartElement::getRotation);
	}

	public static AnimateMinecartInstruction move(ElementLink<MinecartElement> link, Vec3d offset, int ticks) {
		return new AnimateMinecartInstruction(link, offset, ticks, (c, v) -> c.setPositionOffset(v, ticks == 0),
			MinecartElement::getPositionOffset);
	}

	protected AnimateMinecartInstruction(ElementLink<MinecartElement> link, Vec3d totalDelta, int ticks,
		java.util.function.BiConsumer<MinecartElement, Vec3d> setter,
		java.util.function.Function<MinecartElement, Vec3d> getter) {
		super(link, totalDelta, ticks, setter, getter);
	}
}
