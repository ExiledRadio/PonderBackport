package com.exiledradio.ponder.foundation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.opengl.GL11;

import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.api.element.PonderElement;
import com.exiledradio.ponder.api.element.PonderOverlayElement;
import com.exiledradio.ponder.api.element.PonderSceneElement;
import com.exiledradio.ponder.api.element.WorldSectionElement;
import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.api.registration.StoryBoardEntry.SceneOrderingEntry;
import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.api.scene.SceneBuildingUtil;
import com.exiledradio.ponder.foundation.element.WorldSectionElementImpl;
import com.exiledradio.ponder.foundation.instruction.HideAllInstruction;
import com.exiledradio.ponder.foundation.instruction.PonderInstruction;
import com.exiledradio.ponder.foundation.registration.PonderLocalization;
import com.exiledradio.ponder.foundation.render.Outliner;
import com.exiledradio.ponder.foundation.ui.PonderUI;
import com.exiledradio.ponder.util.LerpedFloat;
import com.exiledradio.ponder.util.Matrix;
import com.exiledradio.ponder.util.VecHelper;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.structure.StructureBoundingBox;

/** One compiled scene: its world, its timeline and the elements currently in it. */
public class PonderScene {

	public static final String TITLE_KEY = "header";

	final PonderLocalization localization;
	private boolean finished;
	private int textIndex;
	ResourceLocation sceneId;

	private final List<Integer> keyframeTimes;

	List<PonderInstruction> schedule;
	private final List<PonderInstruction> activeSchedule;
	private final Map<UUID, PonderElement> linkedElements;
	private final Set<PonderElement> elements;
	private final List<PonderTag> tags;
	private final List<SceneOrderingEntry> orderingEntries;

	private final PonderLevel world;
	private final String namespace;
	private final ResourceLocation location;
	private final Outliner outliner;
	private SceneTransform transform;

	private final WorldSectionElement baseWorldSection;
	@Nullable
	private final Entity renderViewEntity;
	private Vec3d pointOfInterest;
	@Nullable
	private Vec3d chasingPointOfInterest;

	int basePlateOffsetX;
	int basePlateOffsetZ;
	int basePlateSize;
	float scaleFactor;
	float yOffset;
	boolean hidePlatformShadow;

	private boolean stoppedCounting;
	private int totalTime;
	private int currentTime;
	private boolean nextUpEnabled = true;

	public PonderScene(@Nullable PonderLevel world, PonderLocalization localization, String namespace,
		ResourceLocation location, Collection<ResourceLocation> tags, Collection<SceneOrderingEntry> orderingEntries) {
		if (world != null)
			world.scene = this;
		this.world = world;
		this.localization = localization;
		pointOfInterest = Vec3d.ZERO;
		textIndex = 1;
		hidePlatformShadow = false;
		this.namespace = namespace;
		this.location = location;
		this.sceneId = new ResourceLocation(namespace, "missing_title");
		outliner = new Outliner();
		elements = new LinkedHashSet<>();
		linkedElements = new HashMap<>();
		this.tags = tags.stream().map(PonderIndex.getTagAccess()::getRegisteredTag).collect(Collectors.toList());
		this.orderingEntries = new ArrayList<>(orderingEntries);
		schedule = new ArrayList<>();
		activeSchedule = new ArrayList<>();
		transform = new SceneTransform();
		basePlateSize = getBounds().getXSize();
		baseWorldSection = new WorldSectionElementImpl();
		keyframeTimes = new ArrayList<>(4);
		scaleFactor = 1;
		yOffset = 0;
		renderViewEntity = world != null ? new EntityArmorStand(world, 0, 0, 0) : null;
		setPointOfInterest(new Vec3d(0, 4, 0));
	}

	public void deselect() {
		forEach(WorldSectionElement.class, WorldSectionElement::resetSelectedBlock);
	}

	/** @return the picked item and the hovered block, or (EMPTY, null) */
	public Pair<ItemStack, BlockPos> rayTraceScene(Vec3d from, Vec3d to) {
		WorldSectionElement bestSection = null;
		Pair<Vec3d, RayTraceResult> bestHit = null;
		double bestDistance = 0;
		for (PonderElement e : elements) {
			if (!(e instanceof WorldSectionElement))
				continue;
			WorldSectionElement wse = (WorldSectionElement) e;
			wse.resetSelectedBlock();
			if (!wse.isVisible())
				continue;
			Pair<Vec3d, RayTraceResult> rayTrace = wse.rayTrace(world, from, to);
			if (rayTrace == null)
				continue;
			double distanceTo = rayTrace.getLeft().distanceTo(from);
			if (bestHit != null && distanceTo >= bestDistance)
				continue;
			bestSection = wse;
			bestHit = rayTrace;
			bestDistance = distanceTo;
		}

		if (bestHit == null)
			return Pair.of(ItemStack.EMPTY, null);

		RayTraceResult hit = bestHit.getRight();
		BlockPos selectedPos = hit.getBlockPos();
		BlockPos origin = new BlockPos(basePlateOffsetX, 0, basePlateOffsetZ);
		if (!world.isInside(selectedPos))
			return Pair.of(ItemStack.EMPTY, null);
		if (new StructureBoundingBox(origin, origin.add(basePlateSize - 1, 0, basePlateSize - 1)).isVecInside(selectedPos)) {
			if (PonderIndex.editingModeActive())
				bestSection.selectBlock(selectedPos);
			return Pair.of(ItemStack.EMPTY, selectedPos);
		}

		bestSection.selectBlock(selectedPos);
		IBlockState state = world.getBlockState(selectedPos);
		ItemStack pick;
		try {
			pick = state.getBlock().getPickBlock(state, hit, world, selectedPos, Minecraft.getMinecraft().player);
		} catch (Exception e) {
			pick = ItemStack.EMPTY;
		}
		return Pair.of(pick, selectedPos);
	}

	public void reset() {
		currentTime = 0;
		activeSchedule.clear();
		schedule.forEach(mdi -> mdi.reset(this));
	}

	public void begin() {
		reset();
		forEach(pe -> pe.reset(this));
		world.restore();
		releaseRenderResources();
		elements.clear();
		linkedElements.clear();
		keyframeTimes.clear();
		transform = new SceneTransform();
		finished = false;
		setPointOfInterest(new Vec3d(0, 4, 0));
		baseWorldSection.setEmpty();
		baseWorldSection.forceApplyFade(1);
		elements.add(baseWorldSection);
		totalTime = 0;
		stoppedCounting = false;
		activeSchedule.addAll(schedule);
		activeSchedule.forEach(i -> i.onScheduled(this));
	}

	/** Frees GL resources held by elements. Safe to call more than once. */
	public void releaseRenderResources() {
		forEach(WorldSectionElementImpl.class, WorldSectionElementImpl::releaseBuffers);
	}

	public WorldSectionElement getBaseWorldSection() {
		return baseWorldSection;
	}

	public float getSceneProgress() {
		return totalTime == 0 ? 0 : currentTime / (float) totalTime;
	}

	public void fadeOut() {
		reset();
		activeSchedule.add(new HideAllInstruction(10, null));
	}

	/** Expects the scene transform to be applied to the GL matrix. */
	public void renderScene(float pt) {
		GlStateManager.pushMatrix();
		forEachVisible(PonderSceneElement.class, e -> e.renderFirst(world, pt));
		for (BlockRenderLayer layer : BlockRenderLayer.values())
			forEachVisible(PonderSceneElement.class, e -> e.renderLayer(world, layer, pt));
		forEachVisible(PonderSceneElement.class, e -> e.renderLast(world, pt));
		if (renderViewEntity != null) {
			renderViewEntity.rotationYaw = renderViewEntity.prevRotationYaw = transform.yRotation.getValue(pt) + 180;
			renderViewEntity.rotationPitch = renderViewEntity.prevRotationPitch = -transform.xRotation.getValue(pt);
			world.renderEntities(renderViewEntity, pt);
			world.renderParticles(renderViewEntity, pt);
		}
		outliner.renderOutlines(pt);
		GlStateManager.popMatrix();
		GlStateManager.color(1, 1, 1, 1);
		GL11.glColor4f(1, 1, 1, 1);
	}

	public void renderOverlay(PonderUI screen, float partialTicks) {
		GlStateManager.pushMatrix();
		forEachVisible(PonderOverlayElement.class, e -> e.render(this, screen, partialTicks));
		GlStateManager.popMatrix();
	}

	public void setPointOfInterest(Vec3d poi) {
		if (chasingPointOfInterest == null)
			pointOfInterest = poi;
		chasingPointOfInterest = poi;
	}

	public Vec3d getPointOfInterest() {
		return pointOfInterest;
	}

	public void tick() {
		if (chasingPointOfInterest != null)
			pointOfInterest = VecHelper.lerp(.25f, pointOfInterest, chasingPointOfInterest);

		outliner.tickOutlines();
		world.tick();
		transform.tick();
		forEach(e -> e.tick(this));

		if (currentTime < totalTime)
			currentTime++;

		for (Iterator<PonderInstruction> iterator = activeSchedule.iterator(); iterator.hasNext(); ) {
			PonderInstruction instruction = iterator.next();
			instruction.tick(this);
			if (instruction.isComplete()) {
				iterator.remove();
				if (instruction.isBlocking())
					break;
				continue;
			}
			if (instruction.isBlocking())
				break;
		}

		if (activeSchedule.isEmpty())
			finished = true;
	}

	public void seekToTime(int time) {
		if (time < currentTime)
			throw new IllegalStateException("Cannot seek backwards. Rewind first.");
		while (currentTime < time && !finished) {
			forEach(e -> e.whileSkipping(this));
			tick();
		}
		forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
	}

	public void addToSceneTime(int time) {
		if (!stoppedCounting)
			totalTime += time;
	}

	public void stopCounting() {
		stoppedCounting = true;
	}

	public void markKeyframe(int offset) {
		if (!stoppedCounting)
			keyframeTimes.add(totalTime + offset);
	}

	public void addElement(PonderElement e) {
		elements.add(e);
	}

	public <E extends PonderElement> void linkElement(E e, ElementLink<E> link) {
		linkedElements.put(link.getId(), e);
	}

	@Nullable
	public <E extends PonderElement> E resolve(ElementLink<E> link) {
		return link.cast(linkedElements.get(link.getId()));
	}

	public <E extends PonderElement> Optional<E> resolveOptional(ElementLink<E> link) {
		return Optional.ofNullable(resolve(link));
	}

	public <E extends PonderElement> void runWith(ElementLink<E> link, Consumer<E> callback) {
		callback.accept(resolve(link));
	}

	public <E extends PonderElement, F> F applyTo(ElementLink<E> link, Function<E, F> function) {
		return function.apply(resolve(link));
	}

	public void forEach(Consumer<? super PonderElement> function) {
		for (PonderElement element : new ArrayList<>(elements))
			function.accept(element);
	}

	public <T extends PonderElement> void forEach(Class<T> type, Consumer<T> function) {
		for (PonderElement element : new ArrayList<>(elements))
			if (type.isInstance(element))
				function.accept(type.cast(element));
	}

	public <T extends PonderElement> void forEachVisible(Class<T> type, Consumer<T> function) {
		for (PonderElement element : new ArrayList<>(elements))
			if (type.isInstance(element) && element.isVisible())
				function.accept(type.cast(element));
	}

	public <T extends Entity> void forEachWorldEntity(Class<T> type, Consumer<T> function) {
		for (Entity entity : new ArrayList<>(world.getEntityList()))
			if (type.isInstance(entity))
				function.accept(type.cast(entity));
	}

	public Supplier<String> registerText(String defaultText) {
		final String key = "text_" + textIndex;
		localization.registerSpecific(sceneId, key, defaultText);
		final ResourceLocation id = sceneId;
		Supplier<String> supplier = () -> localization.getSpecific(id, key);
		textIndex++;
		return supplier;
	}

	public Supplier<String> registerText(String defaultText, Object... params) {
		final String key = "text_" + textIndex;
		localization.registerSpecific(sceneId, key, defaultText);
		final ResourceLocation id = sceneId;
		Supplier<String> supplier = () -> localization.getSpecific(id, key, params);
		textIndex++;
		return supplier;
	}

	public SceneBuilder builder() {
		return new PonderSceneBuilder(this);
	}

	public SceneBuildingUtil getSceneBuildingUtil() {
		return new PonderSceneBuildingUtil(getBounds());
	}

	public String getTitle() {
		return getString(TITLE_KEY);
	}

	public String getString(String key) {
		return localization.getSpecific(sceneId, key);
	}

	public PonderLevel getWorld() {
		return world;
	}

	public String getNamespace() {
		return namespace;
	}

	public int getKeyframeCount() {
		return keyframeTimes.size();
	}

	public int getKeyframeTime(int index) {
		return keyframeTimes.get(index);
	}

	public List<PonderTag> getTags() {
		return tags;
	}

	public List<SceneOrderingEntry> getOrderingEntries() {
		return orderingEntries;
	}

	public ResourceLocation getLocation() {
		return location;
	}

	public Set<PonderElement> getElements() {
		return elements;
	}

	public StructureBoundingBox getBounds() {
		return world == null ? new StructureBoundingBox(0, 0, 0, 0, 0, 0) : world.getBounds();
	}

	public ResourceLocation getId() {
		return sceneId;
	}

	public SceneTransform getTransform() {
		return transform;
	}

	public Outliner getOutliner() {
		return outliner;
	}

	public boolean isFinished() {
		return finished;
	}

	public void setFinished(boolean finished) {
		this.finished = finished;
	}

	public int getBasePlateOffsetX() {
		return basePlateOffsetX;
	}

	public int getBasePlateOffsetZ() {
		return basePlateOffsetZ;
	}

	public boolean shouldHidePlatformShadow() {
		return hidePlatformShadow;
	}

	public int getBasePlateSize() {
		return basePlateSize;
	}

	public float getScaleFactor() {
		return scaleFactor;
	}

	public float getYOffset() {
		return yOffset;
	}

	public int getTotalTime() {
		return totalTime;
	}

	public int getCurrentTime() {
		return currentTime;
	}

	public void setNextUpEnabled(boolean nextUpEnabled) {
		this.nextUpEnabled = nextUpEnabled;
	}

	public boolean isNextUpEnabled() {
		return nextUpEnabled;
	}

	/** The isometric camera: screen params, rotation, and conversions between screen and scene space. */
	public class SceneTransform {

		public LerpedFloat xRotation, yRotation;

		private int width, height;
		private double offset;
		private Matrix cachedMat;
		private float cachedPt = Float.NaN;

		public SceneTransform() {
			xRotation = LerpedFloat.angular().disableSmartAngleChasing().startWithValue(-35);
			yRotation = LerpedFloat.angular().disableSmartAngleChasing().startWithValue(55 + 90);
		}

		public void tick() {
			xRotation.tickChaser();
			yRotation.tickChaser();
		}

		public void updateScreenParams(int width, int height, double offset) {
			this.width = width;
			this.height = height;
			this.offset = offset;
			cachedMat = null;
		}

		/** Applies the transform to the current GL matrix. */
		public void apply(float pt) {
			GlStateManager.translate(width / 2f, height / 2f, 200 + offset);
			GlStateManager.rotate(-35, 1, 0, 0);
			GlStateManager.rotate(55, 0, 1, 0);
			GlStateManager.translate(offset, 0, 0);
			GlStateManager.rotate(-55, 0, 1, 0);
			GlStateManager.rotate(35, 1, 0, 0);
			GlStateManager.rotate(xRotation.getValue(pt), 1, 0, 0);
			GlStateManager.rotate(yRotation.getValue(pt), 0, 1, 0);
			GlStateManager.scale(1, -1, 1);
			float f = 30 * scaleFactor;
			GlStateManager.scale(f, f, f);
			GlStateManager.translate(basePlateSize / -2f - basePlateOffsetX, -1f + yOffset,
				basePlateSize / -2f - basePlateOffsetZ);
		}

		private Matrix buildMatrix(float pt) {
			Matrix m = new Matrix();
			m.translate(width / 2f, height / 2f, 200 + offset);
			m.rotateX(-35);
			m.rotateY(55);
			m.translate(offset, 0, 0);
			m.rotateY(-55);
			m.rotateX(35);
			m.rotateX(xRotation.getValue(pt));
			m.rotateY(yRotation.getValue(pt));
			m.scale(1, -1, 1);
			float f = 30 * scaleFactor;
			m.scale(f, f, f);
			m.translate(basePlateSize / -2f - basePlateOffsetX, -1f + yOffset, basePlateSize / -2f - basePlateOffsetZ);
			return m;
		}

		public Vec3d screenToScene(double x, double y, int depth, float pt) {
			Vec3d vec = new Vec3d(x, y, depth);
			vec = vec.subtract(width / 2f, height / 2f, 200 + offset);
			vec = VecHelper.rotate(vec, 35, EnumFacing.Axis.X);
			vec = VecHelper.rotate(vec, -55, EnumFacing.Axis.Y);
			vec = vec.subtract(offset, 0, 0);
			vec = VecHelper.rotate(vec, 55, EnumFacing.Axis.Y);
			vec = VecHelper.rotate(vec, -35, EnumFacing.Axis.X);
			vec = VecHelper.rotate(vec, -xRotation.getValue(pt), EnumFacing.Axis.X);
			vec = VecHelper.rotate(vec, -yRotation.getValue(pt), EnumFacing.Axis.Y);
			float f = 1f / (30 * scaleFactor);
			vec = new Vec3d(vec.x * f, vec.y * -f, vec.z * f);
			vec = vec.subtract(basePlateSize / -2f - basePlateOffsetX, -1f + yOffset,
				basePlateSize / -2f - basePlateOffsetZ);
			return vec;
		}

		/** @return screen x, y (and z, unused) */
		public Vec3d sceneToScreen(Vec3d vec, float pt) {
			if (cachedMat == null || cachedPt != pt) {
				cachedMat = buildMatrix(pt);
				cachedPt = pt;
			}
			return cachedMat.transform(vec);
		}
	}
}
