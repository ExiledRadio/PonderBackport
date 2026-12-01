package com.exiledradio.ponder.foundation.registration;

import java.io.IOException;
import java.io.InputStream;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.level.PonderLevel;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.datafix.FixTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBoundingBox;

/**
 * Reads vanilla structure-block files ({@code assets/<ns>/ponder/<path>.nbt}) into a scene world.
 * The same format as modern Ponder; files saved by a 1.12 structure block or {@code /ponder export}.
 */
public final class SchematicLoader {

	private SchematicLoader() {
	}

	public static ResourceLocation fileLocation(ResourceLocation schematic) {
		return new ResourceLocation(schematic.getNamespace(), "ponder/" + schematic.getPath() + ".nbt");
	}

	public static void place(ResourceLocation schematic, PonderLevel level) {
		ResourceLocation file = fileLocation(schematic);
		NBTTagCompound nbt;
		try (IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(file);
			 InputStream in = resource.getInputStream()) {
			nbt = CompressedStreamTools.readCompressed(in);
		} catch (IOException e) {
			Ponder.LOGGER.error("Ponder schematic missing or unreadable: {}", file);
			level.setBounds(new StructureBoundingBox(0, 0, 0, 4, 1, 4));
			return;
		}
		place(nbt, level);
	}

	public static void place(NBTTagCompound nbt, PonderLevel level) {
		nbt = Minecraft.getMinecraft().getDataFixer().process(FixTypes.STRUCTURE, nbt);

		NBTTagList sizeTag = nbt.getTagList("size", 3);
		int sx = Math.max(1, sizeTag.getIntAt(0));
		int sy = Math.max(1, sizeTag.getIntAt(1));
		int sz = Math.max(1, sizeTag.getIntAt(2));
		level.setBounds(new StructureBoundingBox(0, 0, 0, sx - 1, sy - 1, sz - 1));

		NBTTagList paletteTag = nbt.getTagList("palette", 10);
		IBlockState[] palette = new IBlockState[paletteTag.tagCount()];
		for (int i = 0; i < palette.length; i++)
			palette[i] = NBTUtil.readBlockState(paletteTag.getCompoundTagAt(i));

		NBTTagList blocks = nbt.getTagList("blocks", 10);
		for (int i = 0; i < blocks.tagCount(); i++) {
			NBTTagCompound b = blocks.getCompoundTagAt(i);
			NBTTagList p = b.getTagList("pos", 3);
			BlockPos pos = new BlockPos(p.getIntAt(0), p.getIntAt(1), p.getIntAt(2));
			int stateIndex = b.getInteger("state");
			if (stateIndex < 0 || stateIndex >= palette.length)
				continue;
			IBlockState state = palette[stateIndex];
			level.setBlockState(pos, state, 2);
			if (b.hasKey("nbt", 10)) {
				NBTTagCompound teTag = b.getCompoundTag("nbt").copy();
				teTag.setInteger("x", pos.getX());
				teTag.setInteger("y", pos.getY());
				teTag.setInteger("z", pos.getZ());
				TileEntity te = level.getTileEntity(pos);
				try {
					if (te != null)
						te.readFromNBT(teTag);
					else {
						te = TileEntity.create(level, teTag);
						if (te != null)
							level.setTileEntity(pos, te);
					}
				} catch (Exception e) {
					Ponder.LOGGER.warn("Tile entity at {} in a Ponder schematic could not be loaded", pos, e);
				}
			}
		}

		NBTTagList entities = nbt.getTagList("entities", 10);
		for (int i = 0; i < entities.tagCount(); i++) {
			NBTTagCompound e = entities.getCompoundTagAt(i);
			NBTTagList p = e.getTagList("pos", 6);
			NBTTagCompound entityTag = e.getCompoundTag("nbt").copy();
			try {
				Entity entity = EntityList.createEntityFromNBT(entityTag, level);
				if (entity == null)
					continue;
				entity.setLocationAndAngles(p.getDoubleAt(0), p.getDoubleAt(1), p.getDoubleAt(2), entity.rotationYaw,
					entity.rotationPitch);
				level.spawnEntity(entity);
			} catch (Exception ex) {
				Ponder.LOGGER.warn("Entity in a Ponder schematic could not be loaded", ex);
			}
		}
	}
}
