package com.exiledradio.ponder.foundation.render;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.lwjgl.opengl.GL11;

import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.util.Color;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Keyed outlines (boxes, lines, block clusters) drawn as thin 3D bars. An outline lasts while it is
 * refreshed each tick and fades out a few ticks after the last refresh.
 */
public class Outliner {

	private static final int FADE_TICKS = 8;

	private final Map<Object, Entry> outlines = new HashMap<>();

	public OutlineParams chaseAABB(Object slot, AxisAlignedBB bb) {
		Entry entry = outlines.get(slot);
		if (entry == null || !(entry.outline instanceof ChasingAABB)) {
			entry = new Entry(new ChasingAABB(bb));
			outlines.put(slot, entry);
		} else
			((ChasingAABB) entry.outline).target(bb);
		entry.ticksTillRemoval = 1;
		return entry.outline.params;
	}

	public OutlineParams showAABB(Object slot, AxisAlignedBB bb) {
		Entry entry = new Entry(new ChasingAABB(bb));
		outlines.put(slot, entry);
		entry.ticksTillRemoval = 1;
		return entry.outline.params;
	}

	public OutlineParams showLine(Object slot, Vec3d start, Vec3d end) {
		Entry entry = outlines.get(slot);
		if (entry == null || !(entry.outline instanceof Line)) {
			entry = new Entry(new Line());
			outlines.put(slot, entry);
		}
		((Line) entry.outline).set(start, end);
		entry.ticksTillRemoval = 1;
		return entry.outline.params;
	}

	public OutlineParams showSelection(Object slot, Selection selection) {
		Entry entry = outlines.get(slot);
		if (entry == null || !(entry.outline instanceof Cluster)) {
			entry = new Entry(new Cluster(selection));
			outlines.put(slot, entry);
		}
		entry.ticksTillRemoval = 1;
		return entry.outline.params;
	}

	public void remove(Object slot) {
		outlines.remove(slot);
	}

	public void tickOutlines() {
		for (Iterator<Entry> it = outlines.values().iterator(); it.hasNext(); ) {
			Entry entry = it.next();
			entry.ticksTillRemoval--;
			entry.outline.tick();
			if (entry.ticksTillRemoval < -FADE_TICKS)
				it.remove();
		}
	}

	public void renderOutlines(float pt) {
		if (outlines.isEmpty())
			return;
		for (Entry entry : outlines.values()) {
			float alpha = 1;
			if (entry.ticksTillRemoval < 0) {
				float t = (entry.ticksTillRemoval + 1 - pt) / -FADE_TICKS;
				alpha = 1 - Math.max(0, Math.min(1, t));
				alpha *= alpha;
			}
			if (alpha <= 1 / 64f)
				continue;
			entry.outline.render(pt, alpha);
		}
	}

	private static class Entry {
		final Outline outline;
		int ticksTillRemoval;

		Entry(Outline outline) {
			this.outline = outline;
		}
	}

	public static class OutlineParams {
		float lineWidth = 1 / 32f;
		int color = 0xffffffff;

		public OutlineParams lineWidth(float width) {
			this.lineWidth = width;
			return this;
		}

		public OutlineParams colored(int argb) {
			this.color = Color.alpha(argb) == 0 ? argb | 0xff000000 : argb;
			return this;
		}
	}

	private abstract static class Outline {
		final OutlineParams params = new OutlineParams();

		void tick() {
		}

		abstract void render(float pt, float alpha);
	}

	private static class ChasingAABB extends Outline {
		AxisAlignedBB prev, current, target;

		ChasingAABB(AxisAlignedBB bb) {
			prev = current = target = bb;
		}

		void target(AxisAlignedBB bb) {
			target = bb;
		}

		@Override
		void tick() {
			prev = current;
			current = lerp(.5f, current, target);
		}

		@Override
		void render(float pt, float alpha) {
			renderBox(lerp(pt, prev, current), params.lineWidth, params.color, alpha);
		}

		private static AxisAlignedBB lerp(float t, AxisAlignedBB a, AxisAlignedBB b) {
			return new AxisAlignedBB(a.minX + (b.minX - a.minX) * t, a.minY + (b.minY - a.minY) * t,
				a.minZ + (b.minZ - a.minZ) * t, a.maxX + (b.maxX - a.maxX) * t, a.maxY + (b.maxY - a.maxY) * t,
				a.maxZ + (b.maxZ - a.maxZ) * t);
		}
	}

	private static class Line extends Outline {
		Vec3d start = Vec3d.ZERO, end = Vec3d.ZERO;

		void set(Vec3d start, Vec3d end) {
			this.start = start;
			this.end = end;
		}

		@Override
		void render(float pt, float alpha) {
			begin();
			BufferBuilder b = Tessellator.getInstance().getBuffer();
			b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
			bar(b, start, end, params.lineWidth / 2, params.color, alpha);
			Tessellator.getInstance().draw();
			end();
		}
	}

	/** The outer edges of a set of blocks. */
	private static class Cluster extends Outline {
		private final Set<Long> cells = new HashSet<>();
		private final java.util.List<double[]> edges = new java.util.ArrayList<>();

		Cluster(Selection selection) {
			for (BlockPos p : selection)
				cells.add(p.toLong());
			computeEdges();
		}

		private boolean has(int x, int y, int z) {
			return cells.contains(new BlockPos(x, y, z).toLong());
		}

		/**
		 * An edge along an axis is shared by four cells. It is drawn unless those four cells are a
		 * flat face (two side by side) or all filled or all empty.
		 */
		private void computeEdges() {
			Set<String> seen = new HashSet<>();
			for (long l : cells) {
				BlockPos p = BlockPos.fromLong(l);
				int x = p.getX(), y = p.getY(), z = p.getZ();
				for (int axis = 0; axis < 3; axis++)
					for (int a = 0; a <= 1; a++)
						for (int c = 0; c <= 1; c++) {
							int ex, ey, ez;
							if (axis == 0) {
								ex = x; ey = y + a; ez = z + c;
							} else if (axis == 1) {
								ex = x + a; ey = y; ez = z + c;
							} else {
								ex = x + a; ey = y + c; ez = z;
							}
							String key = axis + ":" + ex + "," + ey + "," + ez;
							if (!seen.add(key))
								continue;
							boolean[] o = new boolean[4];
							for (int i = 0; i < 4; i++) {
								int da = (i & 1) - 1, dc = ((i >> 1) & 1) - 1;
								if (axis == 0)
									o[i] = has(ex, ey + da, ez + dc);
								else if (axis == 1)
									o[i] = has(ex + da, ey, ez + dc);
								else
									o[i] = has(ex + da, ey + dc, ez);
							}
							int count = (o[0] ? 1 : 0) + (o[1] ? 1 : 0) + (o[2] ? 1 : 0) + (o[3] ? 1 : 0);
							boolean flat = count == 2 && (o[0] == o[1] || o[0] == o[2]);
							if (count == 0 || count == 4 || flat)
								continue;
							double sx = ex, sy = ey, sz = ez;
							double tx = ex + (axis == 0 ? 1 : 0), ty = ey + (axis == 1 ? 1 : 0), tz = ez + (axis == 2 ? 1 : 0);
							edges.add(new double[] {sx, sy, sz, tx, ty, tz});
						}
			}
		}

		@Override
		void render(float pt, float alpha) {
			begin();
			BufferBuilder b = Tessellator.getInstance().getBuffer();
			b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
			float w = params.lineWidth / 2;
			for (double[] e : edges)
				axisBar(b, e[0] - w, e[1] - w, e[2] - w, e[3] + w, e[4] + w, e[5] + w, params.color, alpha);
			Tessellator.getInstance().draw();
			end();
		}
	}

	// ---- drawing ----

	public static void renderBox(AxisAlignedBB bb, float lineWidth, int color, float alpha) {
		begin();
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		float w = lineWidth / 2;
		double[] xs = {bb.minX, bb.maxX}, ys = {bb.minY, bb.maxY}, zs = {bb.minZ, bb.maxZ};
		for (double y : ys)
			for (double z : zs)
				axisBar(b, bb.minX - w, y - w, z - w, bb.maxX + w, y + w, z + w, color, alpha);
		for (double x : xs)
			for (double z : zs)
				axisBar(b, x - w, bb.minY - w, z - w, x + w, bb.maxY + w, z + w, color, alpha);
		for (double x : xs)
			for (double y : ys)
				axisBar(b, x - w, y - w, bb.minZ - w, x + w, y + w, bb.maxZ + w, color, alpha);
		Tessellator.getInstance().draw();
		end();
	}

	private static void begin() {
		GlStateManager.disableTexture2D();
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
			GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
			GlStateManager.DestFactor.ZERO);
		GlStateManager.disableLighting();
		GlStateManager.setActiveTexture(net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit);
		GlStateManager.disableTexture2D();
		GlStateManager.setActiveTexture(net.minecraft.client.renderer.OpenGlHelper.defaultTexUnit);
	}

	private static void end() {
		GlStateManager.setActiveTexture(net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit);
		GlStateManager.enableTexture2D();
		GlStateManager.setActiveTexture(net.minecraft.client.renderer.OpenGlHelper.defaultTexUnit);
		GlStateManager.enableTexture2D();
		GlStateManager.color(1, 1, 1, 1);
	}

	private static final float[] SHADE = {.6f, 1f, .8f, .8f, .7f, .7f}; // down, up, north, south, west, east

	private static void axisBar(BufferBuilder b, double x0, double y0, double z0, double x1, double y1, double z1,
		int color, float alpha) {
		int r = Color.red(color), g = Color.green(color), bl = Color.blue(color);
		int a = Math.round(Color.alpha(color) * alpha);
		// down
		quad(b, r, g, bl, a, SHADE[0], x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
		// up
		quad(b, r, g, bl, a, SHADE[1], x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
		// north
		quad(b, r, g, bl, a, SHADE[2], x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
		// south
		quad(b, r, g, bl, a, SHADE[3], x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
		// west
		quad(b, r, g, bl, a, SHADE[4], x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
		// east
		quad(b, r, g, bl, a, SHADE[5], x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
	}

	/** A bar of half width {@code w} from {@code s} to {@code e}, in any direction. */
	private static void bar(BufferBuilder b, Vec3d s, Vec3d e, float w, int color, float alpha) {
		Vec3d d = e.subtract(s);
		if (d.lengthSquared() < 1e-8)
			return;
		Vec3d n = d.normalize();
		Vec3d helper = Math.abs(n.y) < .99 ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0);
		Vec3d u = n.crossProduct(helper).normalize().scale(w);
		Vec3d v = n.crossProduct(u).normalize().scale(w);
		Vec3d s0 = s.subtract(n.scale(w));
		Vec3d e0 = e.add(n.scale(w));
		Vec3d[] cs = {u.add(v), u.subtract(v), u.scale(-1).subtract(v), v.subtract(u)};
		int r = Color.red(color), g = Color.green(color), bl = Color.blue(color);
		int a = Math.round(Color.alpha(color) * alpha);
		for (int i = 0; i < 4; i++) {
			Vec3d c0 = cs[i], c1 = cs[(i + 1) % 4];
			float shade = i % 2 == 0 ? 1f : .75f;
			quad(b, r, g, bl, a, shade, s0.x + c0.x, s0.y + c0.y, s0.z + c0.z, e0.x + c0.x, e0.y + c0.y, e0.z + c0.z,
				e0.x + c1.x, e0.y + c1.y, e0.z + c1.z, s0.x + c1.x, s0.y + c1.y, s0.z + c1.z);
		}
		// caps
		quad(b, r, g, bl, a, .8f, s0.x + cs[0].x, s0.y + cs[0].y, s0.z + cs[0].z, s0.x + cs[1].x, s0.y + cs[1].y,
			s0.z + cs[1].z, s0.x + cs[2].x, s0.y + cs[2].y, s0.z + cs[2].z, s0.x + cs[3].x, s0.y + cs[3].y, s0.z + cs[3].z);
		quad(b, r, g, bl, a, .8f, e0.x + cs[0].x, e0.y + cs[0].y, e0.z + cs[0].z, e0.x + cs[1].x, e0.y + cs[1].y,
			e0.z + cs[1].z, e0.x + cs[2].x, e0.y + cs[2].y, e0.z + cs[2].z, e0.x + cs[3].x, e0.y + cs[3].y, e0.z + cs[3].z);
	}

	private static void quad(BufferBuilder b, int r, int g, int bl, int a, float shade, double x0, double y0,
		double z0, double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3,
		double z3) {
		int sr = Math.round(r * shade), sg = Math.round(g * shade), sb = Math.round(bl * shade);
		b.pos(x0, y0, z0).color(sr, sg, sb, a).endVertex();
		b.pos(x1, y1, z1).color(sr, sg, sb, a).endVertex();
		b.pos(x2, y2, z2).color(sr, sg, sb, a).endVertex();
		b.pos(x3, y3, z3).color(sr, sg, sb, a).endVertex();
	}
}
