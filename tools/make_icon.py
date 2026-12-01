"""CurseForge icon for Ponder Backport, in the family style.

Same parts as the backport icons: 512px squircle, near-black radial background tinted by the subject,
one centered flat subject with soft gradients and no outlines, eight lavender four-point sparkles in the
backport icons' places. The subject is Ponder's scene: a block on a base plate with a scene text box
pointing at it.

Run: python -I tools/make_icon.py  (needs Pillow). Writes docs/curseforge/icon.png.
"""
import math
import os

from PIL import Image, ImageDraw, ImageFilter

S = 512
SS = 4
N = S * SS


def radial_bg(size, c_in, c_out, cx, cy, radius, falloff=1.15):
    small = 96
    img = Image.new("RGB", (small, small))
    px = img.load()
    for y in range(small):
        for x in range(small):
            d = min(1.0, math.hypot((x + 0.5) / small - cx, (y + 0.5) / small - cy) / radius) ** falloff
            px[x, y] = tuple(int(c_in[i] + (c_out[i] - c_in[i]) * d) for i in range(3))
    return img.resize((size, size), Image.BICUBIC)


def vertical_gradient(c_top, c_bot):
    strip = Image.new("RGB", (1, N))
    for y in range(N):
        f = y / (N - 1)
        strip.putpixel((0, y), tuple(int(c_top[i] + (c_bot[i] - c_top[i]) * f) for i in range(3)))
    return strip.resize((N, N), Image.BICUBIC).convert("RGBA")


def poly_mask(points):
    m = Image.new("L", (N, N), 0)
    ImageDraw.Draw(m).polygon(points, fill=255)
    return m


def tinted(mask, color, alpha=255):
    layer = Image.new("RGBA", mask.size, color + (0,))
    layer.putalpha(mask if alpha == 255 else mask.point(lambda v: v * alpha // 255))
    return layer


def filled(points, gradient):
    layer = gradient.copy()
    layer.putalpha(poly_mask(points))
    return layer


def sparkle_points(cx, cy, r, n=4.2, stretch=1.10):
    pts = []
    for i in range(360):
        t = math.radians(i)
        ct, st = math.cos(t), math.sin(t)
        pts.append((cx + r * math.copysign(abs(ct) ** n, ct), cy - r * stretch * math.copysign(abs(st) ** n, st)))
    return pts


GLOW = (0x6A, 0x8C, 0xD8)
canvas = radial_bg(N, (0x1A, 0x22, 0x36), (0x05, 0x06, 0x0B), 0.5, 0.45, 0.80).convert("RGBA")

# ---------------------------------------------------------------- isometric block on a plate

def iso(cx, cy, s):
    """Corners of an isometric cube of edge s with its top face centered at (cx, cy)."""
    dx, dy = s * math.cos(math.radians(30)), s * 0.5
    top = [(cx, cy - dy), (cx + dx, cy), (cx, cy + dy), (cx - dx, cy)]
    left = [(cx - dx, cy), (cx, cy + dy), (cx, cy + dy + s), (cx - dx, cy + s)]
    right = [(cx, cy + dy), (cx + dx, cy), (cx + dx, cy + s), (cx, cy + dy + s)]
    return top, left, right


PCX, PCY = N * 0.44, N * 0.665
# base plate: a wide flat slab
pdx, pdy, ph = N * 0.30, N * 0.30 * math.tan(math.radians(30)), N * 0.045
p_top = [(PCX, PCY - pdy), (PCX + pdx, PCY), (PCX, PCY + pdy), (PCX - pdx, PCY)]
p_left = [(PCX - pdx, PCY), (PCX, PCY + pdy), (PCX, PCY + pdy + ph), (PCX - pdx, PCY + ph)]
p_right = [(PCX, PCY + pdy), (PCX + pdx, PCY), (PCX + pdx, PCY + ph), (PCX, PCY + pdy + ph)]

glow = poly_mask(p_top + p_right[2:] + p_left[2:]).filter(ImageFilter.GaussianBlur(N * 0.05))
canvas.alpha_composite(tinted(glow.point(lambda v: int(v * 0.45)), GLOW))

canvas.alpha_composite(filled(p_left, vertical_gradient((0x5A, 0x63, 0x78), (0x41, 0x48, 0x5A))))
canvas.alpha_composite(filled(p_right, vertical_gradient((0x46, 0x4D, 0x61), (0x31, 0x37, 0x47))))
canvas.alpha_composite(filled(p_top, vertical_gradient((0x8E, 0x98, 0xAE), (0x6E, 0x78, 0x8E))))

# the block: Ponder's white block, sitting on the plate
s = N * 0.20
top, left, right = iso(PCX, PCY - s - N * 0.000, s)
block_glow = poly_mask(top + [right[1], right[2], left[2], left[3]]).filter(ImageFilter.GaussianBlur(N * 0.035))
canvas.alpha_composite(tinted(block_glow.point(lambda v: int(v * 0.55)), (0xB8, 0xC8, 0xF0)))
canvas.alpha_composite(filled(left, vertical_gradient((0xC6, 0xCB, 0xD8), (0xA7, 0xAD, 0xBD))))
canvas.alpha_composite(filled(right, vertical_gradient((0x9C, 0xA4, 0xB8), (0x80, 0x88, 0x9E))))
canvas.alpha_composite(filled(top, vertical_gradient((0xFB, 0xFC, 0xFF), (0xE2, 0xE6, 0xF2))))

# ---------------------------------------------------------------- scene text box

BX0, BY0, BX1, BY1 = N * 0.535, N * 0.250, N * 0.790, N * 0.390
anchor = top[0][0] + N * 0.0, top[0][1] + (top[2][1] - top[0][1]) * 0.5
# pointer line from the box to the top of the block
line = Image.new("L", (N, N), 0)
ImageDraw.Draw(line).line([(BX0, (BY0 + BY1) / 2), anchor], fill=255, width=int(N * 0.010))
canvas.alpha_composite(tinted(line, (0xEE, 0xEE, 0xF6), alpha=230))
dot = Image.new("L", (N, N), 0)
r = N * 0.012
ImageDraw.Draw(dot).ellipse([anchor[0] - r, anchor[1] - r, anchor[0] + r, anchor[1] + r], fill=255)
canvas.alpha_composite(tinted(dot, (0xEE, 0xEE, 0xF6)))

box = Image.new("L", (N, N), 0)
ImageDraw.Draw(box).rounded_rectangle([BX0, BY0, BX1, BY1], radius=int(N * 0.022), fill=255)
canvas.alpha_composite(tinted(box.filter(ImageFilter.GaussianBlur(N * 0.02)), GLOW, alpha=120))
border = Image.new("L", (N, N), 0)
ImageDraw.Draw(border).rounded_rectangle([BX0, BY0, BX1, BY1], radius=int(N * 0.022), fill=255)
canvas.alpha_composite(tinted(border, (0xD8, 0xDE, 0xF2)))
inner = Image.new("L", (N, N), 0)
pad = N * 0.010
ImageDraw.Draw(inner).rounded_rectangle([BX0 + pad, BY0 + pad, BX1 - pad, BY1 - pad], radius=int(N * 0.015), fill=255)
canvas.alpha_composite(tinted(inner, (0x14, 0x17, 0x24)))
# two lines of "text"
for i, frac in enumerate((0.78, 0.52)):
    ty = BY0 + (BY1 - BY0) * (0.36 + i * 0.30)
    tx0 = BX0 + N * 0.035
    tx1 = tx0 + (BX1 - BX0 - N * 0.07) * frac
    t = Image.new("L", (N, N), 0)
    ImageDraw.Draw(t).rounded_rectangle([tx0, ty - N * 0.011, tx1, ty + N * 0.011], radius=int(N * 0.009), fill=255)
    canvas.alpha_composite(tinted(t, (0xE4, 0xE8, 0xF6)))

# ---------------------------------------------------------------- sparkles (the backport icons' places)

LAV = (0xC2, 0xB2, 0xF2)
SPARKS = [(80, 125, 22), (422, 115, 22), (55, 250, 14), (455, 250, 13), (47, 372, 12), (462, 352, 12),
          (113, 435, 17), (396, 437, 16)]
for x, y, r in SPARKS:
    cx, cy, rad = x * SS, y * SS, r * SS
    m = poly_mask(sparkle_points(cx, cy, rad))
    canvas.alpha_composite(tinted(m.filter(ImageFilter.GaussianBlur(rad * 0.28)), LAV, alpha=135))
    canvas.alpha_composite(tinted(m, (0xF2, 0xEE, 0xFF)))

# ---------------------------------------------------------------- finish

mask = Image.new("L", (N, N), 0)
ImageDraw.Draw(mask).rounded_rectangle([0, 0, N - 1, N - 1], radius=int(N * 0.22), fill=255)
canvas.putalpha(mask)
out = canvas.resize((S, S), Image.LANCZOS)
dest = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "docs", "curseforge", "icon.png")
out.save(dest)
print("wrote", dest)
