"""A GIF writer that keeps indices exactly as given.

Pillow's animated-GIF writer may give later frames their own (remapped, trimmed) color tables while
keeping the transparency index of the first frame. Frames that mark unchanged pixels transparent then
point at a color the frame's table does not have, and browsers draw black and noise (the CurseForge
page showed exactly that). Here every frame uses the one global table: 255 colors plus index 255,
which is reserved for "unchanged" and never used as a color. Pillow only encodes the pixel data (LZW)
of each frame, and the result is checked against the input.

write_gif(frames, path, delay_ms): frames are same-size RGB images.
"""
import io
import struct

import numpy
from PIL import Image

TRANSPARENT = 255


def _palette(frames):
    sample = frames[::max(1, len(frames) // 16)]
    w, h = frames[0].size
    mosaic = Image.new("RGB", (w, h * len(sample)))
    for i, im in enumerate(sample):
        mosaic.paste(im, (0, i * h))
    return mosaic.quantize(255, method=Image.MEDIANCUT)


def _lzw_block(indices, palette_bytes):
    """Pixel data (min code size + sub-blocks) for an index array, encoded by Pillow."""
    im = Image.fromarray(indices.astype(numpy.uint8), "P")
    im.putpalette(palette_bytes)
    buf = io.BytesIO()
    im.save(buf, "GIF", optimize=False, interlace=False)
    data = buf.getvalue()
    check = numpy.array(Image.open(io.BytesIO(data)))
    if not numpy.array_equal(check, indices):
        raise RuntimeError("Pillow remapped the indices of a frame")
    # skip header, logical screen descriptor, global table, then extensions up to the image descriptor
    flags = data[10]
    p = 13 + (3 * (2 << (flags & 7)) if flags & 0x80 else 0)
    while data[p] == 0x21:
        p += 2
        while data[p]:
            p += data[p] + 1
        p += 1
    assert data[p] == 0x2C
    if data[p + 9] & 0xC0:
        raise RuntimeError("Pillow wrote a local color table or interlaced the frame")
    p += 10
    start = p
    p += 1
    while data[p]:
        p += data[p] + 1
    return data[start:p + 1]


def write_gif(frames, path, delay_ms):
    w, h = frames[0].size
    pal = _palette(frames)
    pal_bytes = (pal.getpalette()[:255 * 3] + [0, 0, 0])[:768]
    pal_bytes += [0] * (768 - len(pal_bytes))
    out = bytearray(b"GIF89a")
    out += struct.pack("<HHBBB", w, h, 0xF7, 0, 0)  # global table, 8 bits, 256 entries
    out += bytes(pal_bytes)
    out += b"\x21\xFF\x0BNETSCAPE2.0\x03\x01\x00\x00\x00"  # loop forever
    delay = max(2, round(delay_ms / 10))
    prev = None
    for im in frames:
        idx = numpy.array(im.quantize(palette=pal, dither=Image.NONE))
        if prev is None:
            x0, y0, sub, transparent = 0, 0, idx, False
        else:
            changed = idx != prev
            if not changed.any():
                changed[0, 0] = True  # GIF needs at least one pixel
            ys, xs = numpy.nonzero(changed)
            y0, y1, x0, x1 = ys.min(), ys.max() + 1, xs.min(), xs.max() + 1
            sub = idx[y0:y1, x0:x1].copy()
            sub[~changed[y0:y1, x0:x1]] = TRANSPARENT
            transparent = True
        prev = idx
        # graphic control: disposal 1 (leave in place), transparency flag, delay, transparent index
        out += struct.pack("<BBBBHBB", 0x21, 0xF9, 4, (1 << 2) | (1 if transparent else 0), delay, TRANSPARENT, 0)
        out += struct.pack("<BHHHHB", 0x2C, int(x0), int(y0), sub.shape[1], sub.shape[0], 0)
        out += _lzw_block(sub, pal_bytes)
    out += b"\x3B"
    with open(path, "wb") as f:
        f.write(out)
    return len(out)
