package com.exiledradio.ponder.util;

/** ARGB color helpers. Colors are plain ints so they cost nothing to pass around. */
public final class Color {

	private Color() {
	}

	public static int alpha(int argb) {
		return (argb >>> 24) & 0xff;
	}

	public static int red(int argb) {
		return (argb >> 16) & 0xff;
	}

	public static int green(int argb) {
		return (argb >> 8) & 0xff;
	}

	public static int blue(int argb) {
		return argb & 0xff;
	}

	public static int argb(int a, int r, int g, int b) {
		return (clamp(a) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
	}

	public static int withAlpha(int argb, int alpha) {
		return (argb & 0xffffff) | (clamp(alpha) << 24);
	}

	public static int scaleAlpha(int argb, float factor) {
		return withAlpha(argb, Math.round(alpha(argb) * factor));
	}

	/**
	 * Alpha scaling for text: FontRenderer treats alpha below 4 as opaque, so clamp to at least 4 and
	 * callers skip drawing when the fade is that low.
	 */
	public static int scaleAlphaForText(int argb, float factor) {
		return withAlpha(argb, Math.max(4, Math.round(alpha(argb) * factor)));
	}

	public static int mix(int a, int b, float t) {
		t = Math.max(0, Math.min(1, t));
		return argb(
			Math.round(alpha(a) + (alpha(b) - alpha(a)) * t),
			Math.round(red(a) + (red(b) - red(a)) * t),
			Math.round(green(a) + (green(b) - green(a)) * t),
			Math.round(blue(a) + (blue(b) - blue(a)) * t));
	}

	public static int opaque(int rgb) {
		return rgb | 0xff000000;
	}

	private static int clamp(int c) {
		return c < 0 ? 0 : c > 255 ? 255 : c;
	}
}
