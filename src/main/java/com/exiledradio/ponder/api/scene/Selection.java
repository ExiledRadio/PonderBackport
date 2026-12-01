package com.exiledradio.ponder.api.scene;

import java.util.function.Predicate;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** A set of block positions in a scene. */
public interface Selection extends Iterable<BlockPos>, Predicate<BlockPos> {

	Selection add(Selection other);

	/** Spelled as in modern Ponder. */
	Selection substract(Selection other);

	Selection copy();

	Vec3d getCenter();
}
