package com.exiledradio.ponder.api.element;

import org.apache.commons.lang3.tuple.Pair;

import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.api.scene.Selection;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;

/** A group of the schematic's blocks that fades, moves and rotates together. */
public interface WorldSectionElement extends AnimatedSceneElement {

	void mergeOnto(WorldSectionElement other);

	void set(Selection selection);

	void add(Selection toAdd);

	void erase(Selection toErase);

	void setCenterOfRotation(Vec3d center);

	void stabilizeRotation(Vec3d anchor);

	void selectBlock(BlockPos pos);

	void resetSelectedBlock();

	void queueRedraw();

	boolean isEmpty();

	void setEmpty();

	void setAnimatedRotation(Vec3d eulerAngles, boolean force);

	Vec3d getAnimatedRotation();

	void setAnimatedOffset(Vec3d offset, boolean force);

	Vec3d getAnimatedOffset();

	/** @return the hit in scene space and the block hit, or null */
	Pair<Vec3d, RayTraceResult> rayTrace(PonderLevel world, Vec3d source, Vec3d target);
}
