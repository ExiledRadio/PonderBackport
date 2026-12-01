package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.script.ScriptWorld;

import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.block.IBlockState;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

/**
 * Selections are [x, y, z] or [x1, y1, z1, x2, y2, z2]; directions are "down", "up", "north"...;
 * block states are &lt;blockstate:...&gt; or "minecraft:lever[powered=true]".
 */
@ZenRegister
@ZenClass("mods.ponder.SceneWorld")
public class ZenWorld {

	private final ScriptWorld world;

	ZenWorld(ScriptWorld world) {
		this.world = world;
	}

	@ZenMethod
	public void showSection(int[] selection, @Optional String fadeInDirection) {
		world.showSection(selection, fadeInDirection);
	}

	@ZenMethod
	public void hideSection(int[] selection, @Optional String fadeOutDirection) {
		world.hideSection(selection, fadeOutDirection);
	}

	@ZenMethod
	public ZenSection showIndependentSection(int[] selection, @Optional String fadeInDirection) {
		return new ZenSection(world.showIndependentSection(selection, fadeInDirection));
	}

	@ZenMethod
	public ZenSection showIndependentSectionImmediately(int[] selection) {
		return new ZenSection(world.showIndependentSectionImmediately(selection));
	}

	@ZenMethod
	public ZenSection makeSectionIndependent(int[] selection) {
		return new ZenSection(world.makeSectionIndependent(selection));
	}

	@ZenMethod
	public void showSectionAndMerge(int[] selection, String fadeInDirection, ZenSection section) {
		world.showSectionAndMerge(selection, fadeInDirection, section.link);
	}

	@ZenMethod
	public void hideIndependentSection(ZenSection section, @Optional String fadeOutDirection) {
		world.hideIndependentSection(section.link, fadeOutDirection);
	}

	@ZenMethod
	public void moveSection(ZenSection section, double[] offset, int duration) {
		world.moveSection(section.link, offset, duration);
	}

	@ZenMethod
	public void rotateSection(ZenSection section, double x, double y, double z, int duration) {
		world.rotateSection(section.link, x, y, z, duration);
	}

	@ZenMethod
	public void configureCenterOfRotation(ZenSection section, double[] anchor) {
		world.configureCenterOfRotation(section.link, anchor);
	}

	@ZenMethod
	public void restoreBlocks(int[] selection) {
		world.restoreBlocks(selection);
	}

	@ZenMethod
	public void setBlock(int[] pos, String state, @Optional(valueBoolean = true) boolean spawnParticles) {
		world.setBlock(pos, state, spawnParticles);
	}

	@ZenMethod
	public void setBlockState(int[] pos, IBlockState state, @Optional(valueBoolean = true) boolean spawnParticles) {
		world.setBlock(pos, CraftTweakerMC.getBlockState(state), spawnParticles);
	}

	@ZenMethod
	public void setBlocks(int[] selection, String state, @Optional(valueBoolean = true) boolean spawnParticles) {
		world.setBlocks(selection, state, spawnParticles);
	}

	@ZenMethod
	public void replaceBlocks(int[] selection, String state, @Optional(valueBoolean = true) boolean spawnParticles) {
		world.replaceBlocks(selection, state, spawnParticles);
	}

	@ZenMethod
	public void destroyBlock(int[] pos) {
		world.destroyBlock(pos);
	}

	@ZenMethod
	public void incrementBlockBreakingProgress(int[] pos) {
		world.incrementBlockBreakingProgress(pos);
	}

	@ZenMethod
	public void modifyBlockProperty(int[] selection, String property, String value) {
		world.modifyBlockProperty(selection, property, value);
	}

	@ZenMethod
	public void cycleBlockProperty(int[] pos, String property) {
		world.cycleBlockProperty(pos, property);
	}

	@ZenMethod
	public void toggleRedstonePower(int[] selection) {
		world.toggleRedstonePower(selection);
	}

	@ZenMethod
	public void modifyTileEntityNBT(int[] selection, String snbt) {
		world.modifyTileEntityNBT(selection, snbt);
	}

	@ZenMethod
	public ZenEntity createItemEntity(double[] location, double[] motion, IItemStack stack) {
		return new ZenEntity(world.createItemEntity(location, motion, CraftTweakerMC.getItemStack(stack)));
	}

	@ZenMethod
	public ZenEntity createEntity(String entityId, double[] position, @Optional String nbt) {
		return new ZenEntity(world.createEntity(entityId, position, nbt));
	}

	@ZenMethod
	public void removeEntity(ZenEntity entity) {
		world.removeEntity(entity.link);
	}
}
