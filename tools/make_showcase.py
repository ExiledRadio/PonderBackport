"""Writes the backport showcase schematic used by the dev self-test scene.

Run from the repo root: python -I tools/make_showcase.py
Output: eclipse/ponder/assets/backportshowcase/ponder/showcase.nbt (the pack folder of the dev run).
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_schematics import save, structure  # noqa: E402

V = "villagerbackport:"
UA = "updateaquaticbackport:"
NU = "netherupdatebackport:"
TT = "trailsandtalesbackport:"
BB = "buzzybeesbackport:"
WU = "wildupdatebackport:"

blocks = {}
for x in range(7):
    for z in range(7):
        blocks[(x, 0, z)] = (WU + "deepslate_tiles", {})

# Village & Pillage: campfire in the middle, barrel with a lantern, grindstone
blocks[(3, 1, 3)] = (V + "campfire", {"lit": "false"})
blocks[(1, 1, 1)] = (V + "barrel", {})
blocks[(1, 2, 1)] = (V + "lantern", {})
blocks[(2, 1, 1)] = (V + "grindstone", {})

# Buzzy Bees: a beehive
blocks[(5, 1, 1)] = (BB + "beehive", {})

# Trails & Tales: a small cherry tree and amethyst
blocks[(5, 1, 5)] = (TT + "cherry_log", {})
blocks[(5, 2, 5)] = (TT + "cherry_log", {})
for x in range(4, 7):
    for z in range(4, 7):
        blocks[(x, 3, z)] = (TT + "cherry_leaves", {})
blocks[(5, 4, 5)] = (TT + "cherry_leaves", {})
blocks[(3, 1, 5)] = (TT + "amethyst_cluster", {})

# Nether Update: netherite, ancient debris, crying obsidian, soul lantern on a chain
blocks[(1, 1, 5)] = (NU + "crying_obsidian", {})
blocks[(1, 1, 4)] = (NU + "ancient_debris", {})
blocks[(2, 1, 5)] = (NU + "netherite_block", {})
blocks[(1, 2, 5)] = (NU + "soul_lantern", {})

# Update Aquatic: coral blocks
blocks[(6, 1, 2)] = (UA + "brain_coral_block", {})
blocks[(6, 1, 3)] = (UA + "bubble_coral_block", {})

# Wild Update: mud bricks and a mangrove log
blocks[(0, 1, 2)] = (WU + "mud_bricks", {})
blocks[(0, 1, 3)] = (WU + "mangrove_log", {})

out = os.path.join("eclipse", "ponder", "assets", "backportshowcase", "ponder", "showcase.nbt")
save(out, structure((7, 6, 7), blocks))
