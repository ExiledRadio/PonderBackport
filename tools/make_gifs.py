"""Cut the CurseForge GIFs from the frames `gradlew runClient -Pselftest=gif` recorded.

Usage: python -I tools/make_gifs.py [frames dir] [out dir] [width] [fps]
Defaults: eclipse/gifframes, docs/curseforge/media, 854, 20. Needs Pillow.
Each clip picks, for every 1/fps second, the recorded frame nearest in time, and gets one palette made
from a spread of its frames (no dithering: the UI is flat colors and dither noise costs size). After
the first frame, pixels that did not change are written transparent, which keeps scattered small changes
(a ticking progress bar, a flickering flame) from costing whole frames.
"""
import csv
import os
import sys

import numpy
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FRAMES = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "eclipse", "gifframes")
OUT = sys.argv[2] if len(sys.argv) > 2 else os.path.join(ROOT, "docs", "curseforge", "media")
WIDTH = int(sys.argv[3]) if len(sys.argv) > 3 else 854
FPS = int(sys.argv[4]) if len(sys.argv) > 4 else 20


def load():
    with open(os.path.join(FRAMES, "frames.csv"), newline="") as f:
        return [dict(r, frame=int(r["frame"]), ms=int(r["ms"]), scene_time=int(r["scene_time"])) for r in csv.DictReader(f)]


def in_scene(marker, start, end):
    return lambda r: r["marker"] == marker and r["screen"] == "PonderUI" and start <= r["scene_time"] <= end


# name: (first frame test, last frame test); a clip runs from the first frame passing the first test
# to the last frame passing the second.
CLIPS = {
    "hold-to-ponder": (lambda r: r["marker"] == "inventory", in_scene("showcase", 0, 70)),
    "showcase-village": (in_scene("showcase", 0, 0), in_scene("showcase", 0, 195)),
    "showcase-trails-nether": (in_scene("showcase", 190, 640), in_scene("showcase", 190, 345)),
    "showcase-aquatic-wild": (in_scene("showcase", 340, 640), in_scene("showcase", 340, 495)),
    "showcase-finale": (in_scene("showcase", 490, 640), in_scene("showcase", 490, 9999)),
    "groovy-lamp": (lambda r: r["marker"] == "groovy" and r["screen"] == "PonderUI",
                    lambda r: r["marker"] == "groovy" and r["screen"] == "PonderUI"),
}


# CurseForge's Media tab takes images up to 2 MB. The finale turns the whole scene, so every frame
# changes: it is made smaller and at 10 fps to fit.
CLIP_WIDTH = {"showcase-finale": 640}
CLIP_FPS = {"showcase-finale": 10}


def pick(rows, first, last, fps):
    start = next(i for i, r in enumerate(rows) if first(r))
    end = max(i for i, r in enumerate(rows) if last(r))
    span = rows[start:end + 1]
    t0, t1 = span[0]["ms"], span[-1]["ms"]
    out, j = [], 0
    t = t0
    while t <= t1:
        while j + 1 < len(span) and abs(span[j + 1]["ms"] - t) <= abs(span[j]["ms"] - t):
            j += 1
        out.append(span[j]["frame"])
        t += 1000 / fps
    return out


def main():
    rows = load()
    os.makedirs(OUT, exist_ok=True)
    only = set(sys.argv[5:])
    for name, (first, last) in CLIPS.items():
        if only and name not in only:
            continue
        fps = CLIP_FPS.get(name, FPS)
        frames = pick(rows, first, last, fps)
        width = CLIP_WIDTH.get(name, WIDTH)
        images = []
        for n in frames:
            im = Image.open(os.path.join(FRAMES, "%05d.png" % n)).convert("RGB")
            images.append(im.resize((width, round(im.height * width / im.width)), Image.LANCZOS))
        sample = images[::max(1, len(images) // 16)]
        mosaic = Image.new("RGB", (width, images[0].height * len(sample)))
        for i, im in enumerate(sample):
            mosaic.paste(im, (0, i * im.height))
        palette = mosaic.quantize(255, method=Image.MEDIANCUT)
        out, prev = [], None
        for im in images:
            idx = numpy.array(im.quantize(palette=palette, dither=Image.NONE))
            frame = idx.copy()
            if prev is not None:
                frame[idx == prev] = 255
            prev = idx
            p = Image.fromarray(frame, "P")
            p.putpalette(palette.getpalette()[:255 * 3] + [0, 0, 0])
            out.append(p)
        gif = os.path.join(OUT, name + ".gif")
        out[0].save(gif, save_all=True, append_images=out[1:], duration=1000 // fps, loop=0, optimize=False,
                    transparency=255, disposal=1)
        print("%s: %d frames, %.1f s, %.2f MB" % (name, len(frames), len(frames) / fps, os.path.getsize(gif) / 1e6))

if __name__ == "__main__":
    main()
