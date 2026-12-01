package com.exiledradio.ponder.util;

import net.minecraft.util.math.Vec3d;

/**
 * A 4x4 affine transform built by the same calls as a GL matrix stack (each call post-multiplies),
 * so a scene's GL transform can be mirrored to project scene points onto the screen.
 */
public final class Matrix {

	// row-major
	private final double[] m = new double[16];

	public Matrix() {
		m[0] = m[5] = m[10] = m[15] = 1;
	}

	public Matrix translate(double x, double y, double z) {
		return mul(new double[] {1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z, 0, 0, 0, 1});
	}

	public Matrix scale(double x, double y, double z) {
		return mul(new double[] {x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0, 0, 0, 0, 1});
	}

	/** Same convention as glRotate: degrees, counter-clockwise about the axis. */
	public Matrix rotateX(double deg) {
		double r = Math.toRadians(deg), c = Math.cos(r), s = Math.sin(r);
		return mul(new double[] {1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0, 0, 0, 0, 1});
	}

	public Matrix rotateY(double deg) {
		double r = Math.toRadians(deg), c = Math.cos(r), s = Math.sin(r);
		return mul(new double[] {c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0, 0, 0, 0, 1});
	}

	public Matrix rotateZ(double deg) {
		double r = Math.toRadians(deg), c = Math.cos(r), s = Math.sin(r);
		return mul(new double[] {c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1});
	}

	public Vec3d transform(Vec3d v) {
		return new Vec3d(
			m[0] * v.x + m[1] * v.y + m[2] * v.z + m[3],
			m[4] * v.x + m[5] * v.y + m[6] * v.z + m[7],
			m[8] * v.x + m[9] * v.y + m[10] * v.z + m[11]);
	}

	private Matrix mul(double[] o) {
		double[] r = new double[16];
		for (int row = 0; row < 4; row++)
			for (int col = 0; col < 4; col++) {
				double sum = 0;
				for (int k = 0; k < 4; k++)
					sum += m[row * 4 + k] * o[k * 4 + col];
				r[row * 4 + col] = sum;
			}
		System.arraycopy(r, 0, m, 0, 16);
		return this;
	}
}
