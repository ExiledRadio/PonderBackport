package com.exiledradio.ponder.foundation;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Predicate;

import com.exiledradio.ponder.api.scene.Selection;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public abstract class SelectionImpl implements Selection {

	public static Selection of(StructureBoundingBox bb) {
		return new Simple(bb);
	}

	@Override
	public Selection add(Selection other) {
		return new Compound(this).add(other);
	}

	@Override
	public Selection substract(Selection other) {
		return new Compound(this).substract(other);
	}

	private static class Compound extends SelectionImpl {

		Set<BlockPos> posSet;
		Vec3d center;

		public Compound(Simple initial) {
			posSet = new HashSet<>();
			add(initial);
		}

		public Compound(Selection initial) {
			posSet = new HashSet<>();
			for (BlockPos p : initial)
				posSet.add(p.toImmutable());
		}

		@Override
		public boolean test(BlockPos t) {
			return posSet.contains(t);
		}

		@Override
		public Selection add(Selection other) {
			for (BlockPos p : other)
				posSet.add(p.toImmutable());
			center = null;
			return this;
		}

		@Override
		public Selection substract(Selection other) {
			for (BlockPos p : other)
				posSet.remove(p);
			center = null;
			return this;
		}

		@Override
		public Iterator<BlockPos> iterator() {
			return posSet.iterator();
		}

		@Override
		public Vec3d getCenter() {
			return center == null ? center = evalCenter() : center;
		}

		private Vec3d evalCenter() {
			Vec3d c = Vec3d.ZERO;
			if (posSet.isEmpty())
				return c;
			for (BlockPos blockPos : posSet)
				c = c.add(blockPos.getX(), blockPos.getY(), blockPos.getZ());
			c = c.scale(1f / posSet.size());
			return c.add(.5, .5, .5);
		}

		@Override
		public Selection copy() {
			return new Compound(this);
		}
	}

	private static class Simple extends SelectionImpl {

		private final StructureBoundingBox bb;
		private final Vec3d center;

		public Simple(StructureBoundingBox bb) {
			this.bb = bb;
			this.center = new Vec3d((bb.minX + bb.maxX + 1) / 2d, (bb.minY + bb.maxY + 1) / 2d,
				(bb.minZ + bb.maxZ + 1) / 2d);
		}

		@Override
		public boolean test(BlockPos t) {
			return bb.isVecInside(t);
		}

		@Override
		public Iterator<BlockPos> iterator() {
			return BlockPos.getAllInBox(bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ).iterator();
		}

		@Override
		public Vec3d getCenter() {
			return center;
		}

		@Override
		public Selection copy() {
			return new Simple(new StructureBoundingBox(bb));
		}

		@Override
		public Selection add(Selection other) {
			return new Compound(this).add(other);
		}

		@Override
		public Selection substract(Selection other) {
			return new Compound(this).substract(other);
		}
	}

	/** Not part of the API; used by outlines. */
	public static Predicate<BlockPos> asPredicate(Selection s) {
		return s;
	}
}
