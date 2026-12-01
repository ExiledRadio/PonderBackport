package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.api.element.AnimatedSceneElement;
import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.util.VecHelper;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.Vec3d;

public class FadeOutOfSceneInstruction<T extends AnimatedSceneElement> extends TickingInstruction {

	private final EnumFacing fadeOutTo;
	private final ElementLink<T> link;
	private T element;

	public FadeOutOfSceneInstruction(int fadeOutTicks, EnumFacing fadeOutTo, ElementLink<T> link) {
		super(false, fadeOutTicks);
		this.fadeOutTo = fadeOutTo == null ? null : fadeOutTo.getOpposite();
		this.link = link;
	}

	@Override
	protected void firstTick(PonderScene scene) {
		super.firstTick(scene);
		element = scene.resolve(link);
		if (element == null)
			return;
		element.setVisible(true);
		element.setFade(1);
		element.setFadeVec(fadeOutTo == null ? Vec3d.ZERO : VecHelper.of(fadeOutTo).scale(.5f));
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		if (element == null)
			return;
		float fade = remainingTicks / (float) totalTicks;
		element.setFade(1 - (1 - fade) * (1 - fade));
		if (remainingTicks == 0) {
			element.setVisible(false);
			element.setFade(0);
		}
	}
}
