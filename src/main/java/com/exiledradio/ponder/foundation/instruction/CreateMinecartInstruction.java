package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.api.element.MinecartElement;

import net.minecraft.util.EnumFacing;

public class CreateMinecartInstruction extends FadeIntoSceneInstruction<MinecartElement> {

	public CreateMinecartInstruction(int fadeInTicks, EnumFacing fadeInFrom, MinecartElement element) {
		super(fadeInTicks, fadeInFrom, element);
	}

	@Override
	protected Class<MinecartElement> getElementClass() {
		return MinecartElement.class;
	}
}
