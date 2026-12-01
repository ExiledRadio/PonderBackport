package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.api.PonderPalette;
import com.exiledradio.ponder.foundation.PonderScene;

import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;

public class HighlightValueBoxInstruction extends TickingInstruction {

	private final Vec3d vec;
	private final Vec3d expands;

	public HighlightValueBoxInstruction(Vec3d vec, Vec3d expands, int duration) {
		super(false, duration);
		this.vec = vec;
		this.expands = expands;
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		AxisAlignedBB point = new AxisAlignedBB(vec, vec);
		AxisAlignedBB expanded = point.grow(expands.x, expands.y, expands.z);
		scene.getOutliner()
			.chaseAABB(vec, remainingTicks + 1 >= totalTicks ? point : expanded)
			.lineWidth(1 / 32f)
			.colored(PonderPalette.WHITE.getColor());
	}
}
