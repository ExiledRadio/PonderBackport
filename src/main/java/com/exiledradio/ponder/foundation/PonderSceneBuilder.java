package com.exiledradio.ponder.foundation;

import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import com.exiledradio.ponder.api.ParticleEmitter;
import com.exiledradio.ponder.api.PonderPalette;
import com.exiledradio.ponder.api.Pointing;
import com.exiledradio.ponder.api.element.AnimatedSceneElement;
import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.api.element.EntityElement;
import com.exiledradio.ponder.api.element.InputElementBuilder;
import com.exiledradio.ponder.api.element.MinecartElement;
import com.exiledradio.ponder.api.element.ParrotElement;
import com.exiledradio.ponder.api.element.ParrotPose;
import com.exiledradio.ponder.api.element.TextElementBuilder;
import com.exiledradio.ponder.api.element.WorldSectionElement;
import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.api.scene.DebugInstructions;
import com.exiledradio.ponder.api.scene.EffectInstructions;
import com.exiledradio.ponder.api.scene.OverlayInstructions;
import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.api.scene.SpecialInstructions;
import com.exiledradio.ponder.api.scene.WorldInstructions;
import com.exiledradio.ponder.foundation.element.ElementLinkImpl;
import com.exiledradio.ponder.foundation.element.EntityElementImpl;
import com.exiledradio.ponder.foundation.element.InputWindowElement;
import com.exiledradio.ponder.foundation.element.MinecartElementImpl;
import com.exiledradio.ponder.foundation.element.ParrotElementImpl;
import com.exiledradio.ponder.foundation.element.TextWindowElement;
import com.exiledradio.ponder.foundation.element.WorldSectionElementImpl;
import com.exiledradio.ponder.foundation.instruction.AnimateMinecartInstruction;
import com.exiledradio.ponder.foundation.instruction.AnimateParrotInstruction;
import com.exiledradio.ponder.foundation.instruction.AnimateWorldSectionInstruction;
import com.exiledradio.ponder.foundation.instruction.ChaseAABBInstruction;
import com.exiledradio.ponder.foundation.instruction.CreateMinecartInstruction;
import com.exiledradio.ponder.foundation.instruction.CreateParrotInstruction;
import com.exiledradio.ponder.foundation.instruction.DelayInstruction;
import com.exiledradio.ponder.foundation.instruction.DisplayWorldSectionInstruction;
import com.exiledradio.ponder.foundation.instruction.EmitParticlesInstruction;
import com.exiledradio.ponder.foundation.instruction.FadeOutOfSceneInstruction;
import com.exiledradio.ponder.foundation.instruction.HighlightValueBoxInstruction;
import com.exiledradio.ponder.foundation.instruction.KeyframeInstruction;
import com.exiledradio.ponder.foundation.instruction.LineInstruction;
import com.exiledradio.ponder.foundation.instruction.MarkAsFinishedInstruction;
import com.exiledradio.ponder.foundation.instruction.MovePoiInstruction;
import com.exiledradio.ponder.foundation.instruction.OutlineSelectionInstruction;
import com.exiledradio.ponder.foundation.instruction.PonderInstruction;
import com.exiledradio.ponder.foundation.instruction.ReplaceBlocksInstruction;
import com.exiledradio.ponder.foundation.instruction.RotateSceneInstruction;
import com.exiledradio.ponder.foundation.instruction.ShowInputInstruction;
import com.exiledradio.ponder.foundation.instruction.TextInstruction;
import com.exiledradio.ponder.foundation.instruction.TileEntityDataInstruction;
import com.exiledradio.ponder.util.VecHelper;

import net.minecraft.block.BlockRedstoneTorch;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

/** Enqueues instructions onto a scene's schedule. */
public class PonderSceneBuilder implements SceneBuilder {

	private static final Random RANDOM = new Random();

	private final OverlayInstructions overlay;
	private final WorldInstructions world;
	private final DebugInstructions debug;
	private final EffectInstructions effects;
	private final SpecialInstructions special;

	protected final PonderScene scene;

	public PonderSceneBuilder(PonderScene ponderScene) {
		scene = ponderScene;
		overlay = new PonderOverlayInstructions();
		special = new PonderSpecialInstructions();
		world = new PonderWorldInstructions();
		debug = new PonderDebugInstructions();
		effects = new PonderEffectInstructions();
	}

	@Override
	public OverlayInstructions overlay() {
		return overlay;
	}

	@Override
	public WorldInstructions world() {
		return world;
	}

	@Override
	public DebugInstructions debug() {
		return debug;
	}

	@Override
	public EffectInstructions effects() {
		return effects;
	}

	@Override
	public SpecialInstructions special() {
		return special;
	}

	@Override
	public PonderScene getScene() {
		return scene;
	}

	@Override
	public void title(String sceneId, String title) {
		scene.sceneId = new net.minecraft.util.ResourceLocation(scene.getNamespace(), sceneId);
		scene.localization.registerSpecific(scene.sceneId, PonderScene.TITLE_KEY, title);
	}

	@Override
	public void configureBasePlate(int xOffset, int zOffset, int basePlateSize) {
		scene.basePlateOffsetX = xOffset;
		scene.basePlateOffsetZ = zOffset;
		scene.basePlateSize = basePlateSize;
	}

	@Override
	public void scaleSceneView(float factor) {
		scene.scaleFactor = factor;
	}

	@Override
	public void removeShadow() {
		scene.hidePlatformShadow = true;
	}

	@Override
	public void setSceneOffsetY(float yOffset) {
		scene.yOffset = yOffset;
	}

	@Override
	public void showBasePlate() {
		world.showSection(scene.getSceneBuildingUtil().select().cuboid(
			new BlockPos(scene.getBasePlateOffsetX(), 0, scene.getBasePlateOffsetZ()),
			new Vec3i(scene.getBasePlateSize() - 1, 0, scene.getBasePlateSize() - 1)), EnumFacing.UP);
	}

	@Override
	public void addInstruction(PonderInstruction instruction) {
		scene.schedule.add(instruction);
	}

	@Override
	public void addInstruction(Consumer<PonderScene> callback) {
		addInstruction(PonderInstruction.simple(callback));
	}

	@Override
	public void idle(int ticks) {
		addInstruction(new DelayInstruction(ticks));
	}

	@Override
	public void idleSeconds(int seconds) {
		idle(seconds * 20);
	}

	@Override
	public void markAsFinished() {
		addInstruction(new MarkAsFinishedInstruction());
	}

	@Override
	public void setNextUpEnabled(boolean isEnabled) {
		addInstruction(s -> s.setNextUpEnabled(isEnabled));
	}

	@Override
	public void rotateCameraY(float degrees) {
		addInstruction(new RotateSceneInstruction(0, degrees, true));
	}

	@Override
	public void addKeyframe() {
		addInstruction(KeyframeInstruction.IMMEDIATE);
	}

	@Override
	public void addLazyKeyframe() {
		addInstruction(KeyframeInstruction.DELAYED);
	}

	public class PonderEffectInstructions implements EffectInstructions {

		@Override
		public void emitParticles(Vec3d location, ParticleEmitter emitter, float amountPerCycle, int cycles) {
			addInstruction(new EmitParticlesInstruction(location, emitter, amountPerCycle, cycles));
		}

		@Override
		public ParticleEmitter simpleParticleEmitter(EnumParticleTypes type, Vec3d motion, int... parameters) {
			return (w, x, y, z) -> w.spawnParticle(type, x, y, z, motion.x, motion.y, motion.z, parameters);
		}

		@Override
		public ParticleEmitter particleEmitterWithinBlockSpace(EnumParticleTypes type, Vec3d motion,
			int... parameters) {
			return (w, x, y, z) -> w.spawnParticle(type, Math.floor(x) + RANDOM.nextFloat(),
				Math.floor(y) + RANDOM.nextFloat(), Math.floor(z) + RANDOM.nextFloat(), motion.x, motion.y, motion.z,
				parameters);
		}

		@Override
		public void indicateRedstone(BlockPos pos) {
			createRedstoneParticles(pos, 0xFF0000, 10);
		}

		@Override
		public void indicateSuccess(BlockPos pos) {
			createRedstoneParticles(pos, 0x80FFaa, 10);
		}

		@Override
		public void createRedstoneParticles(BlockPos pos, int color, int amount) {
			// Redstone dust takes its color from the motion arguments; red 0 means "default red".
			double r = Math.max(((color >> 16) & 0xff) / 255d, 0.001);
			double g = ((color >> 8) & 0xff) / 255d;
			double b = (color & 0xff) / 255d;
			ParticleEmitter emitter = (w, x, y, z) -> w.spawnParticle(EnumParticleTypes.REDSTONE,
				Math.floor(x) + RANDOM.nextFloat(), Math.floor(y) + RANDOM.nextFloat(), Math.floor(z) + RANDOM.nextFloat(),
				r, g, b);
			addInstruction(new EmitParticlesInstruction(VecHelper.getCenterOf(pos), emitter, amount, 2));
		}
	}

	public class PonderOverlayInstructions implements OverlayInstructions {

		@Override
		public TextElementBuilder showText(int duration) {
			TextWindowElement textWindowElement = new TextWindowElement();
			addInstruction(new TextInstruction(textWindowElement, duration));
			return textWindowElement.builder(scene);
		}

		@Override
		public TextElementBuilder showOutlineWithText(Selection selection, int duration) {
			TextWindowElement textWindowElement = new TextWindowElement();
			addInstruction(new TextInstruction(textWindowElement, duration, selection));
			return textWindowElement.builder(scene).pointAt(selection.getCenter());
		}

		@Override
		public InputElementBuilder showControls(Vec3d sceneSpace, Pointing direction, int duration) {
			InputWindowElement inputWindowElement = new InputWindowElement(sceneSpace, direction);
			addInstruction(new ShowInputInstruction(inputWindowElement, duration));
			return inputWindowElement.builder();
		}

		@Override
		public void chaseBoundingBoxOutline(PonderPalette color, Object slot, AxisAlignedBB boundingBox, int duration) {
			addInstruction(new ChaseAABBInstruction(color, slot, boundingBox, duration));
		}

		@Override
		public void showCenteredScrollInput(BlockPos pos, EnumFacing side, int duration) {
			showScrollInput(scene.getSceneBuildingUtil().vector().blockSurface(pos, side), side, duration);
		}

		@Override
		public void showScrollInput(Vec3d location, EnumFacing side, int duration) {
			EnumFacing.Axis axis = side.getAxis();
			float s = 1 / 16f;
			float q = 1 / 4f;
			Vec3d expands = new Vec3d(axis == EnumFacing.Axis.X ? s : q, axis == EnumFacing.Axis.Y ? s : q,
				axis == EnumFacing.Axis.Z ? s : q);
			addInstruction(new HighlightValueBoxInstruction(location, expands, duration));
		}

		@Override
		public void showRepeaterScrollInput(BlockPos pos, int duration) {
			float s = 1 / 16f;
			float q = 1 / 6f;
			Vec3d expands = new Vec3d(q, s, q);
			addInstruction(new HighlightValueBoxInstruction(
				scene.getSceneBuildingUtil().vector().blockSurface(pos, EnumFacing.DOWN).add(0, 3 / 16f, 0), expands,
				duration));
		}

		@Override
		public void showFilterSlotInput(Vec3d location, int duration) {
			float s = .1f;
			addInstruction(new HighlightValueBoxInstruction(location, new Vec3d(s, s, s), duration));
		}

		@Override
		public void showFilterSlotInput(Vec3d location, EnumFacing side, int duration) {
			location = location.add(VecHelper.of(side).scale(-3 / 128f));
			Vec3d expands = VecHelper.axisAlignedPlaneOf(side).scale(11 / 128f);
			addInstruction(new HighlightValueBoxInstruction(location, expands, duration));
		}

		@Override
		public void showLine(PonderPalette color, Vec3d start, Vec3d end, int duration) {
			addInstruction(new LineInstruction(color, start, end, duration, false));
		}

		@Override
		public void showBigLine(PonderPalette color, Vec3d start, Vec3d end, int duration) {
			addInstruction(new LineInstruction(color, start, end, duration, true));
		}

		@Override
		public void showOutline(PonderPalette color, Object slot, Selection selection, int duration) {
			addInstruction(new OutlineSelectionInstruction(color, slot, selection, duration));
		}
	}

	public class PonderSpecialInstructions implements SpecialInstructions {

		@Override
		public ElementLink<ParrotElement> createBirb(Vec3d location, Supplier<? extends ParrotPose> pose) {
			ElementLink<ParrotElement> link = new ElementLinkImpl<>(ParrotElement.class);
			ParrotElement parrot = ParrotElementImpl.create(location, pose);
			addInstruction(new CreateParrotInstruction(10, EnumFacing.DOWN, parrot));
			addInstruction(s -> s.linkElement(parrot, link));
			return link;
		}

		@Override
		public void changeBirbPose(ElementLink<ParrotElement> birb, Supplier<? extends ParrotPose> pose) {
			addInstruction(s -> s.resolveOptional(birb).ifPresent(safeBirb -> safeBirb.setPose(pose.get())));
		}

		@Override
		public void movePointOfInterest(Vec3d location) {
			addInstruction(new MovePoiInstruction(location));
		}

		@Override
		public void movePointOfInterest(BlockPos location) {
			movePointOfInterest(VecHelper.getCenterOf(location));
		}

		@Override
		public void rotateParrot(ElementLink<ParrotElement> link, double xRotation, double yRotation,
			double zRotation, int duration) {
			addInstruction(AnimateParrotInstruction.rotate(link, new Vec3d(xRotation, yRotation, zRotation), duration));
		}

		@Override
		public void moveParrot(ElementLink<ParrotElement> link, Vec3d offset, int duration) {
			addInstruction(AnimateParrotInstruction.move(link, offset, duration));
		}

		@Override
		public ElementLink<MinecartElement> createCart(Vec3d location, float angle,
			MinecartElement.MinecartConstructor type) {
			ElementLink<MinecartElement> link = new ElementLinkImpl<>(MinecartElement.class);
			MinecartElement cart = new MinecartElementImpl(location, angle, type);
			addInstruction(new CreateMinecartInstruction(10, EnumFacing.DOWN, cart));
			addInstruction(s -> s.linkElement(cart, link));
			return link;
		}

		@Override
		public void rotateCart(ElementLink<MinecartElement> link, float yRotation, int duration) {
			addInstruction(AnimateMinecartInstruction.rotate(link, yRotation, duration));
		}

		@Override
		public void moveCart(ElementLink<MinecartElement> link, Vec3d offset, int duration) {
			addInstruction(AnimateMinecartInstruction.move(link, offset, duration));
		}

		@Override
		public <T extends AnimatedSceneElement> void hideElement(ElementLink<T> link, EnumFacing direction) {
			addInstruction(new FadeOutOfSceneInstruction<>(15, direction, link));
		}
	}

	public class PonderWorldInstructions implements WorldInstructions {

		@Override
		public void incrementBlockBreakingProgress(BlockPos pos) {
			addInstruction(s -> {
				PonderLevel w = s.getWorld();
				int progress = w.getBlockBreakingProgressions().getOrDefault(pos, -1) + 1;
				if (progress == 9) {
					w.addBlockDestroyEffects(pos, w.getBlockState(pos));
					w.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
					w.setBlockBreakingProgress(pos, 0);
					s.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
				} else
					w.setBlockBreakingProgress(pos, progress + 1);
			});
		}

		@Override
		public void showSection(Selection selection, EnumFacing fadeInDirection) {
			addInstruction(new DisplayWorldSectionInstruction(15, fadeInDirection, selection, scene::getBaseWorldSection));
		}

		@Override
		public void showSectionAndMerge(Selection selection, EnumFacing fadeInDirection,
			ElementLink<WorldSectionElement> link) {
			addInstruction(new DisplayWorldSectionInstruction(15, fadeInDirection, selection, () -> scene.resolve(link)));
		}

		@Override
		public void glueBlockOnto(BlockPos position, EnumFacing fadeInDirection,
			ElementLink<WorldSectionElement> link) {
			addInstruction(new DisplayWorldSectionInstruction(15, fadeInDirection,
				scene.getSceneBuildingUtil().select().position(position), () -> scene.resolve(link), position));
		}

		@Override
		public ElementLink<WorldSectionElement> showIndependentSection(Selection selection,
			EnumFacing fadeInDirection) {
			DisplayWorldSectionInstruction instruction = new DisplayWorldSectionInstruction(15, fadeInDirection,
				selection, null);
			addInstruction(instruction);
			return instruction.createLink(scene);
		}

		@Override
		public ElementLink<WorldSectionElement> showIndependentSectionImmediately(Selection selection) {
			DisplayWorldSectionInstruction instruction = new DisplayWorldSectionInstruction(0, EnumFacing.DOWN,
				selection, null);
			addInstruction(instruction);
			return instruction.createLink(scene);
		}

		@Override
		public void hideSection(Selection selection, EnumFacing fadeOutDirection) {
			WorldSectionElement worldSectionElement = new WorldSectionElementImpl(selection);
			ElementLink<WorldSectionElement> elementLink = new ElementLinkImpl<>(WorldSectionElement.class);
			addInstruction(s -> {
				s.getBaseWorldSection().erase(selection);
				s.linkElement(worldSectionElement, elementLink);
				s.addElement(worldSectionElement);
				worldSectionElement.queueRedraw();
			});
			hideIndependentSection(elementLink, fadeOutDirection);
		}

		@Override
		public void hideIndependentSection(ElementLink<WorldSectionElement> link, EnumFacing fadeOutDirection) {
			addInstruction(new FadeOutOfSceneInstruction<>(15, fadeOutDirection, link));
		}

		@Override
		public void restoreBlocks(Selection selection) {
			addInstruction(s -> s.getWorld().restoreBlocks(selection));
		}

		@Override
		public ElementLink<WorldSectionElement> makeSectionIndependent(Selection selection) {
			WorldSectionElementImpl worldSectionElement = new WorldSectionElementImpl(selection);
			ElementLink<WorldSectionElement> elementLink = new ElementLinkImpl<>(WorldSectionElement.class);
			addInstruction(s -> {
				s.getBaseWorldSection().erase(selection);
				s.linkElement(worldSectionElement, elementLink);
				s.addElement(worldSectionElement);
				worldSectionElement.queueRedraw();
				worldSectionElement.resetAnimatedTransform();
				worldSectionElement.setVisible(true);
				worldSectionElement.forceApplyFade(1);
			});
			return elementLink;
		}

		@Override
		public void rotateSection(ElementLink<WorldSectionElement> link, double xRotation, double yRotation,
			double zRotation, int duration) {
			addInstruction(AnimateWorldSectionInstruction.rotate(link, new Vec3d(xRotation, yRotation, zRotation),
				duration));
		}

		@Override
		public void configureCenterOfRotation(ElementLink<WorldSectionElement> link, Vec3d anchor) {
			addInstruction(s -> s.resolveOptional(link).ifPresent(safe -> safe.setCenterOfRotation(anchor)));
		}

		@Override
		public void configureStabilization(ElementLink<WorldSectionElement> link, Vec3d anchor) {
			addInstruction(s -> s.resolveOptional(link).ifPresent(safe -> safe.stabilizeRotation(anchor)));
		}

		@Override
		public void moveSection(ElementLink<WorldSectionElement> link, Vec3d offset, int duration) {
			addInstruction(AnimateWorldSectionInstruction.move(link, offset, duration));
		}

		@Override
		public void setBlocks(Selection selection, IBlockState state, boolean spawnParticles) {
			addInstruction(new ReplaceBlocksInstruction(selection, $ -> state, true, spawnParticles));
		}

		@Override
		public void destroyBlock(BlockPos pos) {
			setBlock(pos, Blocks.AIR.getDefaultState(), true);
		}

		@Override
		public void setBlock(BlockPos pos, IBlockState state, boolean spawnParticles) {
			setBlocks(scene.getSceneBuildingUtil().select().position(pos), state, spawnParticles);
		}

		@Override
		public void replaceBlocks(Selection selection, IBlockState state, boolean spawnParticles) {
			modifyBlocks(selection, $ -> state, spawnParticles);
		}

		@Override
		public void modifyBlock(BlockPos pos, UnaryOperator<IBlockState> stateFunc, boolean spawnParticles) {
			modifyBlocks(scene.getSceneBuildingUtil().select().position(pos), stateFunc, spawnParticles);
		}

		@Override
		public <T extends Comparable<T>> void cycleBlockProperty(BlockPos pos, IProperty<T> property) {
			modifyBlocks(scene.getSceneBuildingUtil().select().position(pos),
				s -> s.getPropertyKeys().contains(property) ? s.cycleProperty(property) : s, false);
		}

		@Override
		public void modifyBlocks(Selection selection, UnaryOperator<IBlockState> stateFunc, boolean spawnParticles) {
			addInstruction(new ReplaceBlocksInstruction(selection, stateFunc, false, spawnParticles));
		}

		@Override
		public void toggleRedstonePower(Selection selection) {
			modifyBlocks(selection, PonderSceneBuilder::toggledRedstone, false);
		}

		@Override
		public <T extends Entity> void modifyEntities(Class<T> entityClass, Consumer<T> entityCallBack) {
			addInstruction(s -> s.forEachWorldEntity(entityClass, entityCallBack));
		}

		@Override
		public <T extends Entity> void modifyEntitiesInside(Class<T> entityClass, Selection area,
			Consumer<T> entityCallBack) {
			addInstruction(s -> s.forEachWorldEntity(entityClass, e -> {
				if (area.test(new BlockPos(e)))
					entityCallBack.accept(e);
			}));
		}

		@Override
		public void modifyEntity(ElementLink<EntityElement> link, Consumer<Entity> entityCallBack) {
			addInstruction(s -> {
				EntityElement resolve = s.resolve(link);
				if (resolve != null)
					resolve.ifPresent(entityCallBack);
			});
		}

		@Override
		public ElementLink<EntityElement> createEntity(Function<World, Entity> factory) {
			ElementLink<EntityElement> link = new ElementLinkImpl<>(EntityElement.class, UUID.randomUUID());
			addInstruction(s -> {
				PonderLevel w = s.getWorld();
				Entity entity = factory.apply(w);
				EntityElement handle = new EntityElementImpl(entity);
				s.addElement(handle);
				s.linkElement(handle, link);
				w.spawnEntity(entity);
			});
			return link;
		}

		@Override
		public ElementLink<EntityElement> createItemEntity(Vec3d location, Vec3d motion, ItemStack stack) {
			return createEntity(w -> {
				EntityItem itemEntity = new EntityItem(w, location.x, location.y, location.z, stack);
				itemEntity.motionX = motion.x;
				itemEntity.motionY = motion.y;
				itemEntity.motionZ = motion.z;
				return itemEntity;
			});
		}

		@Override
		public void modifyTileEntityNBT(Selection selection, Class<? extends TileEntity> teType,
			Consumer<NBTTagCompound> consumer) {
			modifyTileEntityNBT(selection, teType, consumer, false);
		}

		@Override
		public void modifyTileEntityNBT(Selection selection, Class<? extends TileEntity> teType,
			Consumer<NBTTagCompound> consumer, boolean reDrawBlocks) {
			addInstruction(new TileEntityDataInstruction(selection, teType, nbt -> {
				consumer.accept(nbt);
				return nbt;
			}, reDrawBlocks));
		}

		@Override
		public <T extends TileEntity> void modifyTileEntity(BlockPos position, Class<T> teType, Consumer<T> consumer) {
			addInstruction(s -> {
				TileEntity te = s.getWorld().getTileEntity(position);
				if (teType.isInstance(te))
					consumer.accept(teType.cast(te));
			});
		}
	}

	/** Flips power on a block: POWER 0/15, POWERED, and lit/unlit redstone torches and lamps. */
	@SuppressWarnings({"unchecked", "rawtypes"})
	static IBlockState toggledRedstone(IBlockState s) {
		for (IProperty<?> p : s.getPropertyKeys()) {
			if (p.getName().equals("power") && p instanceof PropertyInteger) {
				int v = s.getValue((PropertyInteger) p);
				s = s.withProperty((PropertyInteger) p, v == 0 ? 15 : 0);
			} else if (p.getName().equals("powered") && p instanceof PropertyBool)
				s = s.cycleProperty((IProperty) p);
		}
		if (s.getBlock() == Blocks.REDSTONE_TORCH)
			return Blocks.UNLIT_REDSTONE_TORCH.getDefaultState()
				.withProperty(BlockRedstoneTorch.FACING, s.getValue(BlockRedstoneTorch.FACING));
		if (s.getBlock() == Blocks.UNLIT_REDSTONE_TORCH)
			return Blocks.REDSTONE_TORCH.getDefaultState()
				.withProperty(BlockRedstoneTorch.FACING, s.getValue(BlockRedstoneTorch.FACING));
		if (s.getBlock() == Blocks.REDSTONE_LAMP)
			return Blocks.LIT_REDSTONE_LAMP.getDefaultState();
		if (s.getBlock() == Blocks.LIT_REDSTONE_LAMP)
			return Blocks.REDSTONE_LAMP.getDefaultState();
		return s;
	}

	public class PonderDebugInstructions implements DebugInstructions {

		@Override
		public void debugSchematic() {
			addInstruction(s -> s.addElement(new WorldSectionElementImpl(s.getSceneBuildingUtil().select().everywhere())));
		}

		@Override
		public void addInstructionInstance(PonderInstruction instruction) {
			addInstruction(instruction);
		}

		@Override
		public void enqueueCallback(Consumer<PonderScene> callback) {
			addInstruction(callback);
		}
	}
}
