package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.element.AnimatedOverlayElementBase;
import com.exiledradio.ponder.foundation.element.AnimatedSceneElementBase;
import com.exiledradio.ponder.util.VecHelper;

import net.minecraft.util.EnumFacing;

public class HideAllInstruction extends TickingInstruction {

	private final EnumFacing fadeOutTo;

	public HideAllInstruction(int fadeOutTicks, EnumFacing fadeOutTo) {
		super(false, fadeOutTicks);
		this.fadeOutTo = fadeOutTo;
	}

	@Override
	protected void firstTick(PonderScene scene) {
		super.firstTick(scene);
		scene.getElements().forEach(element -> {
			if (element instanceof AnimatedSceneElementBase) {
				AnimatedSceneElementBase ase = (AnimatedSceneElementBase) element;
				ase.setFade(1);
				ase.setFadeVec(fadeOutTo == null ? null : VecHelper.of(fadeOutTo).scale(.5f));
			} else if (element instanceof AnimatedOverlayElementBase)
				((AnimatedOverlayElementBase) element).setFade(1);
			else
				element.setVisible(false);
		});
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		float fade = remainingTicks / (float) totalTicks;
		scene.forEach(AnimatedSceneElementBase.class, ase -> ase.setFade(remainingTicks == 0 ? 0 : fade * fade));
		scene.forEach(AnimatedOverlayElementBase.class, aoe -> aoe.setFade(remainingTicks == 0 ? 0 : fade * fade));
	}
}
