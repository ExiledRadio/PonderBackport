package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.api.element.ParrotElement;

import net.minecraft.util.math.Vec3d;

public class AnimateParrotInstruction extends AnimateElementInstruction<ParrotElement> {

	public static AnimateParrotInstruction rotate(ElementLink<ParrotElement> link, Vec3d rotation, int ticks) {
		return new AnimateParrotInstruction(link, rotation, ticks, (p, v) -> p.setRotation(v, ticks == 0),
			ParrotElement::getRotation);
	}

	public static AnimateParrotInstruction move(ElementLink<ParrotElement> link, Vec3d offset, int ticks) {
		return new AnimateParrotInstruction(link, offset, ticks, (p, v) -> p.setPositionOffset(v, ticks == 0),
			ParrotElement::getPositionOffset);
	}

	protected AnimateParrotInstruction(ElementLink<ParrotElement> link, Vec3d totalDelta, int ticks,
		java.util.function.BiConsumer<ParrotElement, Vec3d> setter,
		java.util.function.Function<ParrotElement, Vec3d> getter) {
		super(link, totalDelta, ticks, setter, getter);
	}
}
