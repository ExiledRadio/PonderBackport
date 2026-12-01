package com.exiledradio.ponder.api.scene;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.api.element.EntityElement;
import com.exiledradio.ponder.api.element.WorldSectionElement;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public interface WorldInstructions {

	/** One step of the block-breaking animation; the tenth step breaks the block. */
	void incrementBlockBreakingProgress(BlockPos pos);

	/** Fades the selection into the scene, merged into the base section. */
	void showSection(Selection selection, EnumFacing fadeInDirection);

	/** Fades the selection in and merges it into an independent section once visible. */
	void showSectionAndMerge(Selection selection, EnumFacing fadeInDirection, ElementLink<WorldSectionElement> link);

	/** Shows one block merged into a section, starting at that section's current offset. */
	void glueBlockOnto(BlockPos position, EnumFacing fadeInDirection, ElementLink<WorldSectionElement> link);

	/** Fades the selection in as its own section, which can then be moved and rotated. */
	ElementLink<WorldSectionElement> showIndependentSection(Selection selection, EnumFacing fadeInDirection);

	ElementLink<WorldSectionElement> showIndependentSectionImmediately(Selection selection);

	void hideSection(Selection selection, EnumFacing fadeOutDirection);

	void hideIndependentSection(ElementLink<WorldSectionElement> link, EnumFacing fadeOutDirection);

	/** Puts the blocks back as they were in the schematic. */
	void restoreBlocks(Selection selection);

	/** Splits already-visible blocks off the base section into their own section. */
	ElementLink<WorldSectionElement> makeSectionIndependent(Selection selection);

	void rotateSection(ElementLink<WorldSectionElement> link, double xRotation, double yRotation, double zRotation,
		int duration);

	void configureCenterOfRotation(ElementLink<WorldSectionElement> link, Vec3d anchor);

	void configureStabilization(ElementLink<WorldSectionElement> link, Vec3d anchor);

	void moveSection(ElementLink<WorldSectionElement> link, Vec3d offset, int duration);

	void setBlocks(Selection selection, IBlockState state, boolean spawnParticles);

	void destroyBlock(BlockPos pos);

	void setBlock(BlockPos pos, IBlockState state, boolean spawnParticles);

	/** Like setBlocks, but leaves air alone. */
	void replaceBlocks(Selection selection, IBlockState state, boolean spawnParticles);

	void modifyBlock(BlockPos pos, UnaryOperator<IBlockState> stateFunc, boolean spawnParticles);

	<T extends Comparable<T>> void cycleBlockProperty(BlockPos pos, IProperty<T> property);

	void modifyBlocks(Selection selection, UnaryOperator<IBlockState> stateFunc, boolean spawnParticles);

	/** Toggles power, powered and lit (redstone torches, lamps) on the selection. */
	void toggleRedstonePower(Selection selection);

	<T extends Entity> void modifyEntities(Class<T> entityClass, Consumer<T> entityCallBack);

	<T extends Entity> void modifyEntitiesInside(Class<T> entityClass, Selection area, Consumer<T> entityCallBack);

	void modifyEntity(ElementLink<EntityElement> link, Consumer<Entity> entityCallBack);

	ElementLink<EntityElement> createEntity(Function<World, Entity> factory);

	ElementLink<EntityElement> createItemEntity(Vec3d location, Vec3d motion, ItemStack stack);

	void modifyTileEntityNBT(Selection selection, Class<? extends TileEntity> teType, Consumer<NBTTagCompound> consumer);

	void modifyTileEntityNBT(Selection selection, Class<? extends TileEntity> teType, Consumer<NBTTagCompound> consumer,
		boolean reDrawBlocks);

	<T extends TileEntity> void modifyTileEntity(BlockPos position, Class<T> teType, Consumer<T> consumer);

	/** Modern name for {@link #modifyTileEntityNBT(Selection, Class, Consumer)}. */
	default void modifyBlockEntityNBT(Selection selection, Class<? extends TileEntity> teType,
		Consumer<NBTTagCompound> consumer) {
		modifyTileEntityNBT(selection, teType, consumer);
	}

	/** Modern name for {@link #modifyTileEntityNBT(Selection, Class, Consumer, boolean)}. */
	default void modifyBlockEntityNBT(Selection selection, Class<? extends TileEntity> teType,
		Consumer<NBTTagCompound> consumer, boolean reDrawBlocks) {
		modifyTileEntityNBT(selection, teType, consumer, reDrawBlocks);
	}

	/** Modern name for {@link #modifyTileEntity(BlockPos, Class, Consumer)}. */
	default <T extends TileEntity> void modifyBlockEntity(BlockPos position, Class<T> teType, Consumer<T> consumer) {
		modifyTileEntity(position, teType, consumer);
	}
}
