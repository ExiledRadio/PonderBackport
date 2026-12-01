package com.exiledradio.ponder.foundation.instruction;

import java.util.function.UnaryOperator;

import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.foundation.PonderScene;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;

public class TileEntityDataInstruction extends WorldModifyInstruction {

	private final boolean redraw;
	private final UnaryOperator<NBTTagCompound> data;
	private final Class<? extends TileEntity> type;

	public TileEntityDataInstruction(Selection selection, Class<? extends TileEntity> type,
		UnaryOperator<NBTTagCompound> data, boolean redraw) {
		super(selection);
		this.type = type;
		this.data = data;
		this.redraw = redraw;
	}

	@Override
	protected void runModification(Selection selection, PonderScene scene) {
		PonderLevel level = scene.getWorld();
		for (BlockPos pos : selection) {
			if (!level.isInside(pos))
				continue;
			TileEntity te = level.getTileEntity(pos);
			if (!type.isInstance(te))
				continue;
			NBTTagCompound apply = data.apply(te.writeToNBT(new NBTTagCompound()));
			te.readFromNBT(apply);
		}
	}

	@Override
	protected boolean needsRedraw() {
		return redraw;
	}
}
