"""Re-encode existing GIFs with tools/gifwrite.py (one global table, valid transparency).

Usage: python -I tools/reencode_gifs.py <in.gif> <out.gif> [width] [step]
Decodes every frame to RGB, optionally scales to `width` and keeps every `step`-th frame.
"""
import os
import sys

from PIL import Image, ImageSequence

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gifwrite import write_gif  # noqa: E402

src, dst = sys.argv[1], sys.argv[2]
width = int(sys.argv[3]) if len(sys.argv) > 3 else 0
step = int(sys.argv[4]) if len(sys.argv) > 4 else 1
im = Image.open(src)
delay = im.info.get("duration", 50)
frames = [f.convert("RGB") for f in ImageSequence.Iterator(im)][::step]
if width and width != frames[0].width:
    frames = [f.resize((width, round(f.height * width / f.width)), Image.LANCZOS) for f in frames]
size = write_gif(frames, dst, delay * step)
print("%s: %d frames, %.2f MB" % (os.path.basename(dst), len(frames), size / 1e6))
