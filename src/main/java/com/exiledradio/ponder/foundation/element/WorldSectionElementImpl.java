package com.exiledradio.ponder.foundation.element;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import org.apache.commons.lang3.tuple.Pair;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.element.WorldSectionElement;
import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.render.Outliner;
import com.exiledradio.ponder.foundation.render.SceneRenderHelper;
import com.exiledradio.ponder.foundation.render.SectionBuffers;
import com.exiledradio.ponder.util.VecHelper;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class WorldSectionElementImpl extends AnimatedSceneElementBase implements WorldSectionElement {

	@Nullable
	List<TileEntity> renderedTileEntities;
	@Nullable
	List<ITickable> tickableTileEntities;
	@Nullable
	Selection section;
	boolean redraw;

	Vec3d prevAnimatedOffset = Vec3d.ZERO;
	Vec3d animatedOffset = Vec3d.ZERO;
	Vec3d prevAnimatedRotation = Vec3d.ZERO;
	Vec3d animatedRotation = Vec3d.ZERO;
	Vec3d centerOfRotation = Vec3d.ZERO;
	@Nullable
	Vec3d stabilizationAnchor = null;

	@Nullable
	BlockPos selectedBlock;

	private final Map<BlockRenderLayer, SectionBuffers.Buffer> buffers = new EnumMap<>(BlockRenderLayer.class);
	private boolean buffersBuilt;

	public WorldSectionElementImpl() {
	}

	public WorldSectionElementImpl(Selection section) {
		this.section = section.copy();
		centerOfRotation = section.getCenter();
	}

	@Override
	public void mergeOnto(WorldSectionElement other) {
		setVisible(false);
		if (other.isEmpty())
			other.set(section);
		else
			other.add(section);
	}

	@Override
	public void set(Selection selection) {
		applyNewSelection(selection.copy());
	}

	@Override
	public void add(Selection toAdd) {
		applyNewSelection(section == null ? toAdd.copy() : section.add(toAdd));
	}

	@Override
	public void erase(Selection toErase) {
		if (section != null)
			applyNewSelection(section.substract(toErase));
	}

	private void applyNewSelection(Selection selection) {
		this.section = selection;
		queueRedraw();
	}

	@Override
	public void setCenterOfRotation(Vec3d center) {
		centerOfRotation = center;
	}

	@Override
	public void stabilizeRotation(Vec3d anchor) {
		stabilizationAnchor = anchor;
	}

	@Override
	public void reset(PonderScene scene) {
		super.reset(scene);
		resetAnimatedTransform();
		resetSelectedBlock();
	}

	@Override
	public void selectBlock(BlockPos pos) {
		selectedBlock = pos;
	}

	@Override
	public void resetSelectedBlock() {
		selectedBlock = null;
	}

	public void resetAnimatedTransform() {
		prevAnimatedOffset = Vec3d.ZERO;
		animatedOffset = Vec3d.ZERO;
		prevAnimatedRotation = Vec3d.ZERO;
		animatedRotation = Vec3d.ZERO;
	}

	@Override
	public void queueRedraw() {
		redraw = true;
	}

	@Override
	public boolean isEmpty() {
		return section == null;
	}

	@Override
	public void setEmpty() {
		section = null;
		queueRedraw();
	}

	@Override
	public void setAnimatedRotation(Vec3d eulerAngles, boolean force) {
		this.animatedRotation = eulerAngles;
		if (force)
			prevAnimatedRotation = animatedRotation;
	}

	@Override
	public Vec3d getAnimatedRotation() {
		return animatedRotation;
	}

	@Override
	public void setAnimatedOffset(Vec3d offset, boolean force) {
		this.animatedOffset = offset;
		if (force)
			prevAnimatedOffset = animatedOffset;
	}

	@Override
	public Vec3d getAnimatedOffset() {
		return animatedOffset;
	}

	@Override
	public boolean isVisible() {
		return super.isVisible() && !isEmpty();
	}

	@Override
	public Pair<Vec3d, RayTraceResult> rayTrace(PonderLevel world, Vec3d source, Vec3d target) {
		world.setMask(this.section);
		Vec3d transformedTarget = reverseTransformVec(target);
		Vec3d transformedSource = reverseTransformVec(source);
		RayTraceResult hit = world.rayTraceBlocks(transformedSource, transformedTarget, false, true, false);
		world.clearMask();
		if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK)
			return null;
		double t = hit.hitVec.subtract(transformedTarget).lengthSquared() / source.subtract(target).lengthSquared();
		Vec3d actualHit = VecHelper.lerp((float) t, target, source);
		return Pair.of(actualHit, hit);
	}

	private Vec3d reverseTransformVec(Vec3d in) {
		float pt = Minecraft.getMinecraft().getRenderPartialTicks();
		in = in.subtract(VecHelper.lerp(pt, prevAnimatedOffset, animatedOffset));
		if (!animatedRotation.equals(Vec3d.ZERO) || !prevAnimatedRotation.equals(Vec3d.ZERO)) {
			double rotX = lerp(pt, prevAnimatedRotation.x, animatedRotation.x);
			double rotZ = lerp(pt, prevAnimatedRotation.z, animatedRotation.z);
			double rotY = lerp(pt, prevAnimatedRotation.y, animatedRotation.y);
			in = in.subtract(centerOfRotation);
			in = VecHelper.rotate(in, -rotX, EnumFacing.Axis.X);
			in = VecHelper.rotate(in, -rotZ, EnumFacing.Axis.Z);
			in = VecHelper.rotate(in, -rotY, EnumFacing.Axis.Y);
			in = in.add(centerOfRotation);
			if (stabilizationAnchor != null) {
				in = in.subtract(stabilizationAnchor);
				in = VecHelper.rotate(in, rotX, EnumFacing.Axis.X);
				in = VecHelper.rotate(in, rotZ, EnumFacing.Axis.Z);
				in = VecHelper.rotate(in, rotY, EnumFacing.Axis.Y);
				in = in.add(stabilizationAnchor);
			}
		}
		return in;
	}

	private static double lerp(float pt, double a, double b) {
		return a + (b - a) * pt;
	}

	public void transformGL(float pt) {
		Vec3d vec = VecHelper.lerp(pt, prevAnimatedOffset, animatedOffset);
		GlStateManager.translate(vec.x, vec.y, vec.z);
		if (!animatedRotation.equals(Vec3d.ZERO) || !prevAnimatedRotation.equals(Vec3d.ZERO)) {
			double rotX = lerp(pt, prevAnimatedRotation.x, animatedRotation.x);
			double rotZ = lerp(pt, prevAnimatedRotation.z, animatedRotation.z);
			double rotY = lerp(pt, prevAnimatedRotation.y, animatedRotation.y);
			GlStateManager.translate(centerOfRotation.x, centerOfRotation.y, centerOfRotation.z);
			GlStateManager.rotate((float) rotX, 1, 0, 0);
			GlStateManager.rotate((float) rotY, 0, 1, 0);
			GlStateManager.rotate((float) rotZ, 0, 0, 1);
			GlStateManager.translate(-centerOfRotation.x, -centerOfRotation.y, -centerOfRotation.z);
			if (stabilizationAnchor != null) {
				GlStateManager.translate(stabilizationAnchor.x, stabilizationAnchor.y, stabilizationAnchor.z);
				GlStateManager.rotate((float) -rotX, 1, 0, 0);
				GlStateManager.rotate((float) -rotY, 0, 1, 0);
				GlStateManager.rotate((float) -rotZ, 0, 0, 1);
				GlStateManager.translate(-stabilizationAnchor.x, -stabilizationAnchor.y, -stabilizationAnchor.z);
			}
		}
	}

	@Override
	public void tick(PonderScene scene) {
		prevAnimatedOffset = animatedOffset;
		prevAnimatedRotation = animatedRotation;
		if (!isVisible())
			return;
		loadTilesIfMissing(scene.getWorld());
		PonderLevel world = scene.getWorld();
		renderedTileEntities.removeIf(te -> world.getTileEntity(te.getPos()) != te);
		tickableTileEntities.removeIf(t -> world.getTileEntity(((TileEntity) t).getPos()) != t);
		for (ITickable tickable : new ArrayList<>(tickableTileEntities)) {
			try {
				tickable.update();
			} catch (Exception e) {
				tickableTileEntities.remove(tickable);
				Ponder.LOGGER.error("Tile entity {} failed to tick in a Ponder scene", tickable.getClass().getName(), e);
			}
		}
	}

	@Override
	public void whileSkipping(PonderScene scene) {
		if (redraw) {
			renderedTileEntities = null;
			tickableTileEntities = null;
		}
		redraw = false;
		buffersBuilt = false;
	}

	protected void loadTilesIfMissing(PonderLevel world) {
		if (renderedTileEntities != null)
			return;
		tickableTileEntities = new ArrayList<>();
		renderedTileEntities = new ArrayList<>();
		if (section == null)
			return;
		for (BlockPos pos : section) {
			TileEntity te = world.getTileEntity(pos);
			if (te == null)
				continue;
			if (te instanceof ITickable)
				tickableTileEntities.add((ITickable) te);
			renderedTileEntities.add(te);
		}
	}

	@Override
	protected void renderFirst(PonderLevel world, float fade, float pt) {
		if (redraw) {
			renderedTileEntities = null;
			tickableTileEntities = null;
			buffersBuilt = false;
		}
		GlStateManager.pushMatrix();
		transformGL(pt);
		SceneRenderHelper.pushFadeLight(lightFromFade(fade));
		renderTileEntities(world, pt);
		renderBreakingOverlays(world);
		SceneRenderHelper.popFadeLight();
		GlStateManager.popMatrix();
	}

	@Override
	protected void renderLayer(PonderLevel world, BlockRenderLayer layer, float fade, float pt) {
		if (!buffersBuilt) {
			rebuildBuffers(world);
			buffersBuilt = true;
		}
		SectionBuffers.Buffer buffer = buffers.get(layer);
		if (buffer == null)
			return;
		GlStateManager.pushMatrix();
		transformGL(pt);
		SceneRenderHelper.pushFadeLight(lightFromFade(fade));
		SectionBuffers.draw(buffer, layer);
		SceneRenderHelper.popFadeLight();
		GlStateManager.popMatrix();
	}

	@Override
	protected void renderLast(PonderLevel world, float fade, float pt) {
		redraw = false;
		if (selectedBlock == null)
			return;
		IBlockState state = world.getBlockState(selectedBlock);
		if (state.getBlock().isAir(state, world, selectedBlock))
			return;
		AxisAlignedBB bb = state.getSelectedBoundingBox(world, selectedBlock);
		if (bb == null)
			return;
		GlStateManager.pushMatrix();
		transformGL(pt);
		Outliner.renderBox(bb.grow(1 / 128d), 1 / 64f, 0xffefefef, 1);
		GlStateManager.popMatrix();
	}

	private void rebuildBuffers(PonderLevel world) {
		releaseBuffers();
		if (section == null)
			return;
		world.setMask(section);
		try {
			buffers.putAll(SectionBuffers.build(world, section));
		} finally {
			world.clearMask();
		}
	}

	public void releaseBuffers() {
		buffers.values().forEach(SectionBuffers.Buffer::delete);
		buffers.clear();
		buffersBuilt = false;
	}

	private void renderTileEntities(PonderLevel world, float pt) {
		loadTilesIfMissing(world);
		TileEntityRendererDispatcher dispatcher = TileEntityRendererDispatcher.instance;
		World prevWorld = dispatcher.world;
		Entity prevEntity = dispatcher.entity;
		dispatcher.world = world;
		if (dispatcher.entity == null)
			dispatcher.entity = Minecraft.getMinecraft().player;
		try {
			Iterator<TileEntity> iterator = renderedTileEntities.iterator();
			while (iterator.hasNext()) {
				TileEntity te = iterator.next();
				if (dispatcher.getRenderer(te) == null)
					continue;
				BlockPos pos = te.getPos();
				try {
					SceneRenderHelper.prepareTileEntityState();
					dispatcher.render(te, pos.getX(), pos.getY(), pos.getZ(), pt);
				} catch (Exception e) {
					iterator.remove();
					Ponder.LOGGER.error("Tile entity {} could not be rendered in a Ponder scene",
						te.getClass().getName(), e);
				}
			}
		} finally {
			dispatcher.world = prevWorld;
			dispatcher.entity = prevEntity;
			SceneRenderHelper.restoreAfterTileEntities();
		}
	}

	private void renderBreakingOverlays(PonderLevel world) {
		if (section == null || world.getBlockBreakingProgressions().isEmpty())
			return;
		SectionBuffers.renderBreaking(world, section, world.getBlockBreakingProgressions());
	}
}
