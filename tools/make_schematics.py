"""Writes the built-in example schematics (vanilla 1.12 structure-block .nbt format, gzip).

Run from the repo root: python -I tools/make_schematics.py
"""
import gzip
import os
import struct

TAG_END, TAG_INT, TAG_STRING, TAG_LIST, TAG_COMPOUND = 0, 3, 8, 9, 10


def w_str(out, s):
    b = s.encode("utf-8")
    out += struct.pack(">H", len(b)) + b


def w_payload(out, tag_type, value):
    if tag_type == TAG_INT:
        out += struct.pack(">i", value)
    elif tag_type == TAG_STRING:
        w_str(out, value)
    elif tag_type == TAG_LIST:
        elem_type, items = value
        out += struct.pack(">bi", elem_type if items else TAG_END, len(items))
        for item in items:
            w_payload(out, elem_type, item)
    elif tag_type == TAG_COMPOUND:
        for name, (t, v) in value.items():
            out += struct.pack(">b", t)
            w_str(out, name)
            w_payload(out, t, v)
        out += struct.pack(">b", TAG_END)


def ints(*xs):
    return (TAG_LIST, (TAG_INT, list(xs)))


def structure(size, blocks):
    """blocks: dict (x, y, z) -> (name, {prop: value})"""
    palette = []
    index = {}
    entries = []
    for pos, state in sorted(blocks.items()):
        key = (state[0], tuple(sorted(state[1].items())))
        if key not in index:
            index[key] = len(palette)
            props = {k: (TAG_STRING, v) for k, v in state[1].items()}
            comp = {"Name": (TAG_STRING, state[0])}
            if props:
                comp["Properties"] = (TAG_COMPOUND, props)
            palette.append(comp)
        entries.append({"pos": ints(*pos), "state": (TAG_INT, index[key])})
    root = {
        "DataVersion": (TAG_INT, 1343),
        "size": ints(*size),
        "palette": (TAG_LIST, (TAG_COMPOUND, palette)),
        "blocks": (TAG_LIST, (TAG_COMPOUND, entries)),
        "entities": (TAG_LIST, (TAG_COMPOUND, [])),
        "author": (TAG_STRING, "Ponder Backport"),
    }
    out = bytearray()
    out += struct.pack(">b", TAG_COMPOUND)
    w_str(out, "")
    w_payload(out, TAG_COMPOUND, root)
    return bytes(out)


def plate(size, height, block="minecraft:stone"):
    return {(x, 0, z): (block, {"variant": "stone"}) for x in range(size) for z in range(size)}


def save(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with gzip.open(path, "wb") as f:
        f.write(data)
    print("wrote", path)


ROOT = os.path.join("src", "main", "resources", "assets", "ponder", "ponder")

if __name__ == "__main__":
    blocks = plate(5, 1)
    save(os.path.join(ROOT, "debug", "scene_1.nbt"), structure((5, 2, 5), blocks))
    # ponder:basic, the default schematic of script scenes (PonderJS's ponderjs:basic)
    save(os.path.join(ROOT, "basic.nbt"), structure((5, 5, 5), blocks))

    blocks = plate(5, 1)
    blocks[(1, 1, 2)] = ("minecraft:piston", {"facing": "east", "extended": "false"})
    blocks[(3, 1, 2)] = ("minecraft:cobblestone", {})
    save(os.path.join(ROOT, "example", "piston.nbt"), structure((5, 3, 5), blocks))

    blocks = plate(5, 1)
    blocks[(1, 1, 2)] = ("minecraft:lever", {"facing": "up_x", "powered": "false"})
    blocks[(2, 1, 2)] = ("minecraft:redstone_lamp", {})
    save(os.path.join(ROOT, "example", "lever.nbt"), structure((5, 3, 5), blocks))
