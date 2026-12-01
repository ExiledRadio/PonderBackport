package com.exiledradio.ponder.util;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class VecHelper {

	private VecHelper() {
	}

	public static Vec3d getCenterOf(BlockPos pos) {
		return new Vec3d(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5);
	}

	public static Vec3d lerp(float t, Vec3d from, Vec3d to) {
		return from.add(to.subtract(from).scale(t));
	}

	public static Vec3d of(EnumFacing face) {
		return new Vec3d(face.getXOffset(), face.getYOffset(), face.getZOffset());
	}

	public static Vec3d rotate(Vec3d vec, double deg, EnumFacing.Axis axis) {
		if (deg == 0)
			return vec;
		if (vec == Vec3d.ZERO)
			return vec;
		float angle = (float) (deg / 180f * Math.PI);
		double sin = Math.sin(angle);
		double cos = Math.cos(angle);
		double x = vec.x;
		double y = vec.y;
		double z = vec.z;
		if (axis == EnumFacing.Axis.X)
			return new Vec3d(x, y * cos - z * sin, z * cos + y * sin);
		if (axis == EnumFacing.Axis.Y)
			return new Vec3d(x * cos + z * sin, y, z * cos - x * sin);
		return new Vec3d(x * cos - y * sin, y * cos + x * sin, z);
	}

	/** Two unit vectors spanning the plane perpendicular to {@code face}, summed. */
	public static Vec3d axisAlignedPlaneOf(EnumFacing face) {
		Vec3d n = of(face);
		return new Vec3d(1 - Math.abs(n.x), 1 - Math.abs(n.y), 1 - Math.abs(n.z));
	}
}
