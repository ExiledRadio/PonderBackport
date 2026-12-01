# CurseForge project fields

What to fill in on curseforge.com > Create a Project (Minecraft > Mods).

| Field | Value |
|---|---|
| Name | Ponder Backport |
| Slug | `ponder-backport` ("Ponder Legacy" is taken by wu_xiao_ya's port; Re Ponder Legacy also uses that name in game) |
| Summary | Create's Ponder for 1.12.2: hold [W] on an item to watch animated scenes that explain it. |
| Description | Paste `DESCRIPTION.md` (markdown editor) |
| Main category | API and Library |
| Other categories | Utility & QoL, Map and Information |
| License | MIT License |
| Source | https://github.com/ExiledRadio/PonderBackport |
| Issues | GitHub issues of that repository, or leave blank |
| Discord | https://discord.gg/kxQvMDJBTN |
| Logo | `icon.png` (512x512, family style, made by `tools/make_icon.py`) |

## First file

| Field | Value |
|---|---|
| File | `build/libs/PonderBackport-1.0.0.jar` (not `-sources`) |
| Display name | Ponder Backport 1.0.0 |
| Release type | Release (or Beta for a tester round) |
| Game version | 1.12.2 |
| Mod loader | Forge |
| Environment | Client (server: optional, does nothing there) |
| Java | Java 8 |
| Changelog | `CHANGELOG.md`, section 1.0.0 |
| Relations | Optional dependency: GroovyScript, CraftTweaker |

## Images

Uploaded to the project's Media tab (project 1843915). DESCRIPTION.md links the hosted copies
(`media.forgecdn.net/attachments/2310/421..427`, the `-v2` uploads of 2026-12-01; Hold [W] is
2310/442, retaken in daytime on terrain without the HUD). The first uploads
(2310/239..245) were written by Pillow's animated save and showed black noise in browsers; see
tools/gifwrite.py. CurseForge takes images up to 2 MB; all are under it, 854 px wide (the finale 560 px at 10 fps).

| File | Length | Where |
|---|---|---|
| `showcase-finale.gif` | 7.6 s (10 fps) | top of the page, under the summary: the whole showcase turning, "All built on Backport Core" |
| `hold-to-ponder.gif` | 5.4 s | For players: inventory tooltip at noon in a forest (seed 1, no HUD), Hold [W] fills, the scene opens |
| `groovy-lamp.gif` | 7.1 s | For modpack makers: the redstone lamp scene from the GroovyScript example in SCRIPTING.md |
| `showcase-village.gif` | 9.8 s | For mod authors: Village & Pillage campfire lit, Buzzy Bees |
| `showcase-trails-nether.gif` | 7.8 s | For mod authors: Trails & Tales cherry grove, Nether Update |
| `showcase-aquatic-wild.gif` | 7.8 s | spare: Update Aquatic and Wild Update, for the gallery |

Remake them: `gradlew runClient -Pselftest=gif` with the backport dev jars and the GroovyScript run jars
(see the self-test line in the project notes), then `python -I tools/make_gifs.py`. Rebuild without
`-Pselftest` afterwards.

The showcase scene is a dev-only scene (`src/selftest`, schematic in `eclipse/ponder/`); the released mod
does not contain it.
