package com.exiledradio.ponder.script;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.api.element.EntityElement;
import com.exiledradio.ponder.api.element.WorldSectionElement;
import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.api.scene.SceneBuildingUtil;
import com.exiledradio.ponder.api.scene.WorldInstructions;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;

/** world() for scripts: positions as [x, y, z], selections as [x, y, z] or [x1, y1, z1, x2, y2, z2]. */
public class ScriptWorld {

	private final SceneBuilder scene;
	private final SceneBuildingUtil util;

	ScriptWorld(SceneBuilder scene, SceneBuildingUtil util) {
		this.scene = scene;
		this.util = util;
	}

	private WorldInstructions w() {
		return scene.world();
	}

	public WorldInstructions getRaw() {
		return scene.world();
	}

	public void showSection(Object selection, Object fadeInDirection) {
		w().showSection(ScriptValues.selection(selection, util), ScriptValues.facing(fadeInDirection));
	}

	public void showSectionAndMerge(Object selection, Object fadeInDirection, ElementLink<WorldSectionElement> link) {
		w().showSectionAndMerge(ScriptValues.selection(selection, util), ScriptValues.facing(fadeInDirection), link);
	}

	public void glueBlockOnto(Object pos, Object fadeInDirection, ElementLink<WorldSectionElement> link) {
		w().glueBlockOnto(ScriptValues.pos(pos), ScriptValues.facing(fadeInDirection), link);
	}

	public ElementLink<WorldSectionElement> showIndependentSection(Object selection, Object fadeInDirection) {
		return w().showIndependentSection(ScriptValues.selection(selection, util), ScriptValues.facing(fadeInDirection));
	}

	public ElementLink<WorldSectionElement> showIndependentSectionImmediately(Object selection) {
		return w().showIndependentSectionImmediately(ScriptValues.selection(selection, util));
	}

	public void hideSection(Object selection, Object fadeOutDirection) {
		w().hideSection(ScriptValues.selection(selection, util), ScriptValues.facing(fadeOutDirection));
	}

	public void hideIndependentSection(ElementLink<WorldSectionElement> link, Object fadeOutDirection) {
		w().hideIndependentSection(link, ScriptValues.facing(fadeOutDirection));
	}

	public void restoreBlocks(Object selection) {
		w().restoreBlocks(ScriptValues.selection(selection, util));
	}

	public ElementLink<WorldSectionElement> makeSectionIndependent(Object selection) {
		return w().makeSectionIndependent(ScriptValues.selection(selection, util));
	}

	public void rotateSection(ElementLink<WorldSectionElement> link, double x, double y, double z, int duration) {
		w().rotateSection(link, x, y, z, duration);
	}

	public void moveSection(ElementLink<WorldSectionElement> link, Object offset, int duration) {
		w().moveSection(link, ScriptValues.vec(offset), duration);
	}

	public void configureCenterOfRotation(ElementLink<WorldSectionElement> link, Object anchor) {
		w().configureCenterOfRotation(link, ScriptValues.vec(anchor));
	}

	public void configureStabilization(ElementLink<WorldSectionElement> link, Object anchor) {
		w().configureStabilization(link, ScriptValues.vec(anchor));
	}

	public void setBlock(Object pos, Object state) {
		setBlock(pos, state, true);
	}

	public void setBlock(Object pos, Object state, boolean spawnParticles) {
		w().setBlock(ScriptValues.pos(pos), ScriptValues.state(state), spawnParticles);
	}

	public void setBlocks(Object selection, Object state) {
		setBlocks(selection, state, true);
	}

	public void setBlocks(Object selection, Object state, boolean spawnParticles) {
		w().setBlocks(ScriptValues.selection(selection, util), ScriptValues.state(state), spawnParticles);
	}

	public void replaceBlocks(Object selection, Object state, boolean spawnParticles) {
		w().replaceBlocks(ScriptValues.selection(selection, util), ScriptValues.state(state), spawnParticles);
	}

	public void destroyBlock(Object pos) {
		w().destroyBlock(ScriptValues.pos(pos));
	}

	public void incrementBlockBreakingProgress(Object pos) {
		w().incrementBlockBreakingProgress(ScriptValues.pos(pos));
	}

	public void modifyBlock(Object pos, UnaryOperator<IBlockState> function, boolean spawnParticles) {
		w().modifyBlock(ScriptValues.pos(pos), function, spawnParticles);
	}

	public void modifyBlocks(Object selection, UnaryOperator<IBlockState> function, boolean spawnParticles) {
		w().modifyBlocks(ScriptValues.selection(selection, util), function, spawnParticles);
	}

	/** Sets one property: modifyBlockProperty([1, 1, 2], "powered", "true"). */
	public void modifyBlockProperty(Object selection, String property, String value) {
		w().modifyBlocks(ScriptValues.selection(selection, util),
			s -> ScriptValues.withProperty(s, property, value), false);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	public void cycleBlockProperty(Object pos, String property) {
		w().modifyBlock(ScriptValues.pos(pos), s -> {
			net.minecraft.block.properties.IProperty p = ScriptValues.property(s, property);
			return s.cycleProperty(p);
		}, false);
	}

	public void toggleRedstonePower(Object selection) {
		w().toggleRedstonePower(ScriptValues.selection(selection, util));
	}

	public ElementLink<EntityElement> createItemEntity(Object location, Object motion, Object stack) {
		return w().createItemEntity(ScriptValues.vec(location), ScriptValues.vec(motion), ScriptValues.stack(stack));
	}

	/** createEntity("minecraft:pig", [2.5, 1, 2.5]) */
	public ElementLink<EntityElement> createEntity(String entityId, Object position) {
		return createEntity(entityId, position, null);
	}

	/** createEntity("minecraft:pig", [2.5, 1, 2.5], "{NoAI:1b}") */
	public ElementLink<EntityElement> createEntity(String entityId, Object position, String nbt) {
		Vec3d pos = ScriptValues.vec(position);
		ResourceLocation id = new ResourceLocation(entityId);
		return w().createEntity(world -> {
			Entity entity = EntityList.createEntityByIDFromName(id, world);
			if (entity == null)
				throw new IllegalArgumentException("Unknown entity " + entityId);
			if (nbt != null && !nbt.isEmpty()) {
				try {
					NBTTagCompound tag = entity.writeToNBT(new NBTTagCompound());
					tag.merge(JsonToNBT.getTagFromJson(nbt));
					entity.readFromNBT(tag);
				} catch (Exception e) {
					throw new IllegalArgumentException("Bad entity NBT " + nbt, e);
				}
			}
			entity.setLocationAndAngles(pos.x, pos.y, pos.z, 180, 0);
			entity.rotationYaw = entity.prevRotationYaw = 180;
			return entity;
		});
	}

	public void modifyEntity(ElementLink<EntityElement> link, Consumer<Entity> callback) {
		w().modifyEntity(link, callback);
	}

	public void removeEntity(ElementLink<EntityElement> link) {
		w().modifyEntity(link, Entity::setDead);
	}

	public void modifyTileEntityNBT(Object selection, Consumer<NBTTagCompound> consumer) {
		modifyTileEntityNBT(selection, false, consumer);
	}

	public void modifyTileEntityNBT(Object selection, boolean reDrawBlocks, Consumer<NBTTagCompound> consumer) {
		w().modifyTileEntityNBT(ScriptValues.selection(selection, util), TileEntity.class, consumer, reDrawBlocks);
	}

	/** Merges SNBT into tile entities: modifyTileEntityNBT([2, 1, 2], "{Items:[]}"). */
	public void modifyTileEntityNBT(Object selection, String snbt) {
		NBTTagCompound patch;
		try {
			patch = JsonToNBT.getTagFromJson(snbt);
		} catch (Exception e) {
			throw new IllegalArgumentException("Bad NBT " + snbt, e);
		}
		w().modifyTileEntityNBT(ScriptValues.selection(selection, util), TileEntity.class, tag -> tag.merge(patch), true);
	}

	public void modifyBlockEntityNBT(Object selection, Consumer<NBTTagCompound> consumer) {
		modifyTileEntityNBT(selection, consumer);
	}

	public void modifyBlockEntityNBT(Object selection, boolean reDrawBlocks, Consumer<NBTTagCompound> consumer) {
		modifyTileEntityNBT(selection, reDrawBlocks, consumer);
	}
}
