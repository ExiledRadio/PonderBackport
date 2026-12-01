package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.api.element.AnimatedSceneElement;
import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.element.ElementLinkImpl;
import com.exiledradio.ponder.util.VecHelper;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.Vec3d;

public abstract class FadeIntoSceneInstruction<T extends AnimatedSceneElement> extends TickingInstruction {

	protected EnumFacing fadeInFrom;
	protected T element;
	private ElementLink<T> elementLink;

	public FadeIntoSceneInstruction(int fadeInTicks, EnumFacing fadeInFrom, T element) {
		super(false, fadeInTicks);
		this.fadeInFrom = fadeInFrom;
		this.element = element;
	}

	@Override
	protected void firstTick(PonderScene scene) {
		super.firstTick(scene);
		scene.addElement(element);
		element.setVisible(true);
		element.setFade(0);
		element.setFadeVec(fadeInFrom == null ? Vec3d.ZERO : VecHelper.of(fadeInFrom).scale(.5f));
		if (elementLink != null)
			scene.linkElement(element, elementLink);
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		float fade = totalTicks == 0 ? 1 : remainingTicks / (float) totalTicks;
		element.setFade(1 - fade * fade);
		// Settle both the previous and current value: a single setFade(1) after a 0-tick fade leaves
		// previous = 0, and the element bobs in from its fade direction on every frame forever.
		if (remainingTicks == 0)
			element.forceApplyFade(1);
	}

	public ElementLink<T> createLink(PonderScene scene) {
		elementLink = new ElementLinkImpl<>(getElementClass());
		scene.linkElement(element, elementLink);
		return elementLink;
	}

	protected abstract Class<T> getElementClass();
}
