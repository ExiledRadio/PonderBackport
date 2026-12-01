package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.api.element.ParrotElement;

import net.minecraft.util.EnumFacing;

public class CreateParrotInstruction extends FadeIntoSceneInstruction<ParrotElement> {

	public CreateParrotInstruction(int fadeInTicks, EnumFacing fadeInFrom, ParrotElement element) {
		super(fadeInTicks, fadeInFrom, element);
	}

	@Override
	protected Class<ParrotElement> getElementClass() {
		return ParrotElement.class;
	}
}
