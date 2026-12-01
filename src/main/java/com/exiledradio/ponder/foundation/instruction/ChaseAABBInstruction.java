package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.api.PonderPalette;
import com.exiledradio.ponder.foundation.PonderScene;

import net.minecraft.util.math.AxisAlignedBB;

public class ChaseAABBInstruction extends TickingInstruction {

	private final AxisAlignedBB bb;
	private final Object slot;
	private final PonderPalette color;

	public ChaseAABBInstruction(PonderPalette color, Object slot, AxisAlignedBB bb, int ticks) {
		super(false, ticks);
		this.color = color;
		this.slot = slot;
		this.bb = bb;
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		scene.getOutliner().chaseAABB(slot, bb).lineWidth(1 / 16f).colored(color.getColor());
	}
}
