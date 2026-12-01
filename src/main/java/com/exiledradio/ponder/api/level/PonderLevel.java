package com.exiledradio.ponder.api.level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.element.WorldSectionElement;
import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.PonderScene;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProviderSingle;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.storage.SaveHandlerMP;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/**
 * The world a scene plays in: the schematic's blocks, tile entities and entities, kept apart from the
 * real world. It never fires WorldEvent.Load and never attaches capabilities, so other mods never
 * see it as a real world. Client only.
 */
public class PonderLevel extends World {

	@Nullable
	public PonderScene scene;

	protected final Map<BlockPos, IBlockState> blocks = new LinkedHashMap<>();
	protected final Map<BlockPos, TileEntity> tileEntities = new LinkedHashMap<>();
	protected final List<Entity> entities = new ArrayList<>();

	protected final Map<BlockPos, IBlockState> originalBlocks = new HashMap<>();
	protected final Map<BlockPos, NBTTagCompound> originalTileEntities = new HashMap<>();
	protected final List<NBTTagCompound> originalEntities = new ArrayList<>();
	protected final Map<BlockPos, Integer> blockBreakingProgressions = new HashMap<>();

	protected StructureBoundingBox bounds;
	protected final ParticleManager particles;
	private final EmptyChunk emptyChunk;

	@Nullable
	private Selection mask;
	private boolean currentlyTickingEntities;

	public PonderLevel() {
		super(new SaveHandlerMP(), new WorldInfo(new WorldSettings(0, GameType.CREATIVE, false, false, WorldType.FLAT),
			"ponder"), new Provider(), new Profiler(), true);
		provider.setWorld(this);
		chunkProvider = createChunkProvider();
		emptyChunk = new EmptyChunk(this, 0, 0);
		bounds = new StructureBoundingBox(0, 0, 0, 0, 0, 0);
		particles = new ParticleManager(this, Minecraft.getMinecraft().getTextureManager());
		copyModdedParticleFactories();
	}

	/** Mods register particle factories on the game's particle manager only; borrow them. */
	@SuppressWarnings("unchecked")
	private void copyModdedParticleFactories() {
		try {
			Map<Integer, IParticleFactory> source = ReflectionHelper.getPrivateValue(ParticleManager.class,
				Minecraft.getMinecraft().effectRenderer, "particleTypes", "field_178932_g");
			Map<Integer, IParticleFactory> target = ReflectionHelper.getPrivateValue(ParticleManager.class, particles,
				"particleTypes", "field_178932_g");
			source.forEach(target::putIfAbsent);
		} catch (Exception e) {
			Ponder.LOGGER.debug("Could not copy modded particle factories", e);
		}
	}

	// ---- schematic & backup ----

	public StructureBoundingBox getBounds() {
		return bounds;
	}

	public void setBounds(StructureBoundingBox bounds) {
		this.bounds = bounds;
	}

	public void createBackup() {
		originalBlocks.clear();
		originalTileEntities.clear();
		originalEntities.clear();
		originalBlocks.putAll(blocks);
		tileEntities.forEach((pos, te) -> originalTileEntities.put(pos, te.writeToNBT(new NBTTagCompound())));
		for (Entity e : entities) {
			NBTTagCompound tag = new NBTTagCompound();
			if (e.writeToNBTOptional(tag))
				originalEntities.add(tag);
		}
	}

	public void restore() {
		entities.clear();
		loadedEntityList.clear();
		blocks.clear();
		tileEntities.clear();
		blockBreakingProgressions.clear();
		blocks.putAll(originalBlocks);
		originalTileEntities.forEach((pos, tag) -> {
			TileEntity te = TileEntity.create(this, tag);
			if (te != null)
				addTile(pos, te);
		});
		for (NBTTagCompound tag : originalEntities) {
			Entity entity = EntityList.createEntityFromNBT(tag, this);
			if (entity != null)
				spawnEntity(entity);
		}
		particles.clearEffects(this);
		PonderIndex.forEachPlugin(plugin -> plugin.onPonderLevelRestore(this));
	}

	public void restoreBlocks(Selection selection) {
		for (BlockPos p : selection) {
			if (originalBlocks.containsKey(p))
				blocks.put(p.toImmutable(), originalBlocks.get(p));
			NBTTagCompound tag = originalTileEntities.get(p);
			if (tag != null) {
				TileEntity te = TileEntity.create(this, tag);
				if (te != null)
					addTile(p.toImmutable(), te);
			}
		}
		redraw();
	}

	private void redraw() {
		if (scene != null)
			scene.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
	}

	// ---- masks & light ----

	public void setMask(@Nullable Selection mask) {
		this.mask = mask;
	}

	public void clearMask() {
		this.mask = null;
	}

	@Override
	public int getCombinedLight(BlockPos pos, int lightValue) {
		return 15 << 20 | 15 << 4;
	}

	@Override
	public int getLightFor(EnumSkyBlock type, BlockPos pos) {
		return 15;
	}

	@Override
	public int getLightFromNeighborsFor(EnumSkyBlock type, BlockPos pos) {
		return 15;
	}

	@Override
	public int getLight(BlockPos pos) {
		return 15;
	}

	@Override
	public int getLight(BlockPos pos, boolean checkNeighbors) {
		return 15;
	}

	@Override
	public int getLightFromNeighbors(BlockPos pos) {
		return 15;
	}

	@Override
	public boolean canSeeSky(BlockPos pos) {
		return true;
	}

	@Override
	public float getSunBrightness(float partialTicks) {
		return 1;
	}

	@Override
	public Biome getBiome(BlockPos pos) {
		return Biomes.PLAINS;
	}

	@Override
	public boolean isAnyPlayerWithinRangeAt(double x, double y, double z, double range) {
		return true; // spawner animations
	}

	// ---- blocks ----

	@Override
	public IBlockState getBlockState(BlockPos pos) {
		if (mask != null && !mask.test(pos))
			return Blocks.AIR.getDefaultState();
		if (currentlyTickingEntities && pos.getY() < 0)
			return Blocks.AIR.getDefaultState();
		IBlockState state = blocks.get(pos);
		return state == null ? Blocks.AIR.getDefaultState() : state;
	}

	@Override
	public boolean setBlockState(BlockPos pos, IBlockState newState, int flags) {
		pos = pos.toImmutable();
		IBlockState old = blocks.get(pos);
		if (newState.getBlock() == Blocks.AIR)
			blocks.remove(pos);
		else
			blocks.put(pos, newState);

		TileEntity existing = tileEntities.get(pos);
		if (existing != null && (old == null || existing.shouldRefresh(this, pos, old, newState))) {
			existing.invalidate();
			tileEntities.remove(pos);
			existing = null;
		}
		if (existing == null && newState.getBlock().hasTileEntity(newState)) {
			TileEntity te = newState.getBlock().createTileEntity(this, newState);
			if (te != null)
				addTile(pos, te);
		} else if (existing != null)
			existing.updateContainingBlockInfo();
		return true;
	}

	@Override
	public boolean isAirBlock(BlockPos pos) {
		IBlockState state = getBlockState(pos);
		return state.getBlock().isAir(state, this, pos);
	}

	@Override
	public boolean isSideSolid(BlockPos pos, EnumFacing side, boolean _default) {
		return getBlockState(pos).isSideSolid(this, pos, side);
	}

	@Nullable
	@Override
	public TileEntity getTileEntity(BlockPos pos) {
		return tileEntities.get(pos);
	}

	@Override
	public void setTileEntity(BlockPos pos, @Nullable TileEntity te) {
		if (te == null)
			removeTileEntity(pos);
		else
			addTile(pos.toImmutable(), te);
	}

	@Override
	public void removeTileEntity(BlockPos pos) {
		TileEntity te = tileEntities.remove(pos);
		if (te != null)
			te.invalidate();
	}

	protected void addTile(BlockPos pos, TileEntity te) {
		te.setWorld(this);
		te.setPos(pos);
		te.validate();
		TileEntity previous = tileEntities.put(pos, te);
		if (previous != null && previous != te)
			previous.invalidate();
	}

	public Map<BlockPos, IBlockState> getBlockMap() {
		return blocks;
	}

	public Iterable<TileEntity> getTileEntities() {
		return tileEntities.values();
	}

	public void setBlockBreakingProgress(BlockPos pos, int damage) {
		if (damage == 0)
			blockBreakingProgressions.remove(pos);
		else
			blockBreakingProgressions.put(pos, damage - 1);
	}

	public Map<BlockPos, Integer> getBlockBreakingProgressions() {
		return blockBreakingProgressions;
	}

	public void addBlockDestroyEffects(BlockPos pos, IBlockState state) {
		if (state.getBlock() != Blocks.AIR)
			particles.addBlockDestroyEffects(pos, state);
	}

	// ---- entities ----

	@Override
	public boolean spawnEntity(Entity entity) {
		if (entity.world != this)
			entity.setWorld(this);
		entities.add(entity);
		loadedEntityList.add(entity);
		return true;
	}

	@Override
	public void removeEntity(Entity entity) {
		entity.setDead();
	}

	public List<Entity> getEntityList() {
		return entities;
	}

	@Override
	public <T extends Entity> List<T> getEntitiesWithinAABB(Class<? extends T> clazz, AxisAlignedBB aabb,
		@Nullable com.google.common.base.Predicate<? super T> filter) {
		List<T> list = new ArrayList<>();
		for (Entity e : entities) {
			if (!clazz.isInstance(e) || !e.getEntityBoundingBox().intersects(aabb))
				continue;
			T t = clazz.cast(e);
			if (filter == null || filter.apply(t))
				list.add(t);
		}
		return list;
	}

	@Override
	public List<Entity> getEntitiesInAABBexcluding(@Nullable Entity except, AxisAlignedBB aabb,
		@Nullable com.google.common.base.Predicate<? super Entity> filter) {
		List<Entity> list = new ArrayList<>();
		for (Entity e : entities) {
			if (e == except || !e.getEntityBoundingBox().intersects(aabb))
				continue;
			if (filter == null || filter.apply(e))
				list.add(e);
		}
		return list;
	}

	// ---- particles ----

	@Override
	public void spawnParticle(EnumParticleTypes type, double x, double y, double z, double xSpeed, double ySpeed,
		double zSpeed, int... parameters) {
		particles.spawnEffectParticle(type.getParticleID(), x, y, z, xSpeed, ySpeed, zSpeed, parameters);
	}

	@Override
	public void spawnParticle(EnumParticleTypes type, boolean ignoreRange, double x, double y, double z,
		double xSpeed, double ySpeed, double zSpeed, int... parameters) {
		spawnParticle(type, x, y, z, xSpeed, ySpeed, zSpeed, parameters);
	}

	@Override
	public void spawnAlwaysVisibleParticle(int id, double x, double y, double z, double xSpeed, double ySpeed,
		double zSpeed, int... parameters) {
		particles.spawnEffectParticle(id, x, y, z, xSpeed, ySpeed, zSpeed, parameters);
	}

	public void addParticle(Particle particle) {
		particles.addEffect(particle);
	}

	// ---- tick & render ----

	public void tick() {
		currentlyTickingEntities = true;
		particles.updateEffects();
		for (Iterator<Entity> iterator = entities.iterator(); iterator.hasNext(); ) {
			Entity entity = iterator.next();
			entity.ticksExisted++;
			entity.lastTickPosX = entity.prevPosX = entity.posX;
			entity.lastTickPosY = entity.prevPosY = entity.posY;
			entity.lastTickPosZ = entity.prevPosZ = entity.posZ;
			entity.prevRotationYaw = entity.rotationYaw;
			entity.prevRotationPitch = entity.rotationPitch;
			try {
				entity.onUpdate();
			} catch (Exception e) {
				Ponder.LOGGER.error("Entity {} failed to tick in a Ponder scene", EntityList.getKey(entity), e);
				entity.setDead();
			}
			if (entity.posY <= -.5f)
				entity.setDead();
			if (entity.isDead) {
				iterator.remove();
				loadedEntityList.remove(entity);
			}
		}
		currentlyTickingEntities = false;
	}

	/**
	 * Draws every entity. {@code camera} supplies the view angles for name tags and billboards; it
	 * must sit at the scene origin.
	 */
	public void renderEntities(Entity camera, float pt) {
		RenderManager rm = Minecraft.getMinecraft().getRenderManager();
		World prevWorld = rm.world;
		Entity prevView = rm.renderViewEntity;
		float prevViewX = rm.playerViewX;
		float prevViewY = rm.playerViewY;
		boolean prevShadow = rm.isRenderShadow();
		rm.setWorld(this);
		rm.renderViewEntity = camera;
		rm.playerViewX = camera.rotationPitch;
		rm.playerViewY = camera.rotationYaw;
		rm.setRenderShadow(false);
		RenderHelper.enableStandardItemLighting();
		for (Entity entity : entities) {
			if (entity.ticksExisted == 0) {
				entity.lastTickPosX = entity.posX;
				entity.lastTickPosY = entity.posY;
				entity.lastTickPosZ = entity.posZ;
			}
			double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * pt;
			double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * pt;
			double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * pt;
			float yaw = entity.prevRotationYaw + MathHelper.wrapDegrees(entity.rotationYaw - entity.prevRotationYaw) * pt;
			try {
				rm.renderEntity(entity, x, y, z, yaw, pt, false);
			} catch (Exception e) {
				Ponder.LOGGER.error("Entity {} could not be rendered in a Ponder scene", EntityList.getKey(entity), e);
				entity.setDead();
			}
		}
		RenderHelper.disableStandardItemLighting();
		rm.setRenderShadow(prevShadow);
		rm.playerViewX = prevViewX;
		rm.playerViewY = prevViewY;
		rm.setWorld(prevWorld);
		rm.renderViewEntity = prevView;
	}

	/** {@code camera} must sit at the scene origin with the scene camera's yaw and pitch. */
	public void renderParticles(Entity camera, float pt) {
		ActiveRenderInfo.updateRenderInfo(camera, false);
		Minecraft.getMinecraft().entityRenderer.enableLightmap();
		particles.renderLitParticles(camera, pt);
		particles.renderParticles(camera, pt);
		Minecraft.getMinecraft().entityRenderer.disableLightmap();
		GlStateManager.depthMask(true);
	}

	// ---- plumbing ----

	@Override
	protected IChunkProvider createChunkProvider() {
		return new IChunkProvider() {
			@Nullable
			@Override
			public Chunk getLoadedChunk(int x, int z) {
				return emptyChunk;
			}

			@Override
			public Chunk provideChunk(int x, int z) {
				return emptyChunk;
			}

			@Override
			public boolean tick() {
				return false;
			}

			@Override
			public String makeString() {
				return "PonderChunkProvider";
			}

			@Override
			public boolean isChunkGeneratedAt(int x, int z) {
				return true;
			}
		};
	}

	@Override
	protected boolean isChunkLoaded(int x, int z, boolean allowEmpty) {
		return true;
	}

	public boolean isInside(BlockPos pos) {
		return bounds.isVecInside(pos);
	}

	public Predicate<BlockPos> boundsTest() {
		return bounds::isVecInside;
	}

	/** One biome, no world generator hooks. */
	private static class Provider extends WorldProviderSurface {
		@Override
		protected void init() {
			hasSkyLight = true;
			biomeProvider = new BiomeProviderSingle(Biomes.PLAINS);
		}
	}
}
