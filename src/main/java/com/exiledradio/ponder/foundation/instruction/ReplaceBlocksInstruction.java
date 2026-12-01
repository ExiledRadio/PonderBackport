package com.exiledradio.ponder.foundation.instruction;

import java.util.function.UnaryOperator;

import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.foundation.PonderScene;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;

public class ReplaceBlocksInstruction extends WorldModifyInstruction {

	private final UnaryOperator<IBlockState> stateToUse;
	private final boolean replaceAir;
	private final boolean spawnParticles;

	public ReplaceBlocksInstruction(Selection selection, UnaryOperator<IBlockState> stateToUse, boolean replaceAir,
		boolean spawnParticles) {
		super(selection);
		this.stateToUse = stateToUse;
		this.replaceAir = replaceAir;
		this.spawnParticles = spawnParticles;
	}

	@Override
	protected void runModification(Selection selection, PonderScene scene) {
		PonderLevel level = scene.getWorld();
		for (BlockPos pos : selection) {
			if (!level.isInside(pos))
				continue;
			IBlockState prevState = level.getBlockState(pos);
			if (!replaceAir && prevState.getBlock() == Blocks.AIR)
				continue;
			if (spawnParticles)
				level.addBlockDestroyEffects(pos, prevState);
			level.setBlockState(pos, stateToUse.apply(prevState), 3);
		}
	}

	@Override
	protected boolean needsRedraw() {
		return true;
	}
}
