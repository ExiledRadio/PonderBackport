# CurseForge project fields

What to fill in on curseforge.com > Create a Project (Minecraft > Mods).

| Field | Value |
|---|---|
| Name | Ponder Legacy |
| Slug | `ponder-legacy` (check it is free; the mod's `url` in gradle.properties should then point at it) |
| Summary | Create's Ponder for 1.12.2: hold [W] on an item to watch animated scenes that explain it. |
| Description | Paste `DESCRIPTION.md` (markdown editor) |
| Main category | API and Library |
| Other categories | Utility & QoL, Map and Information |
| License | MIT License |
| Source | the GitHub repository, once it exists (none yet; DESCRIPTION.md links `ExiledRadio/PonderLegacy`) |
| Issues | GitHub issues of that repository, or leave blank |
| Discord | https://discord.gg/kxQvMDJBTN |
| Logo | 400x400 PNG of our own. Do not use Ponder's block icon: the page would look like the official Ponder project. |

## First file

| Field | Value |
|---|---|
| File | `build/libs/PonderLegacy-1.0.0.jar` (not `-sources`) |
| Display name | Ponder Legacy 1.0.0 |
| Release type | Release (or Beta for a tester round) |
| Game version | 1.12.2 |
| Mod loader | Forge |
| Environment | Client (server: optional, does nothing there) |
| Java | Java 8 |
| Changelog | `CHANGELOG.md`, section 1.0.0 |
| Relations | Optional dependency: GroovyScript, CraftTweaker |

## Images

Upload the GIFs in `media/` in the Media tab, then replace each `MEDIA_URL/<name>.gif` in DESCRIPTION.md
with the address CurseForge gives that upload. All are under 4 MB, 854 px wide (the finale 640 px).

| File | Length | Where |
|---|---|---|
| `showcase-finale.gif` | 7.6 s | top of the page, under the summary: the whole showcase turning, "All built on Backport Core" |
| `hold-to-ponder.gif` | 5.6 s | For players: inventory tooltip, Hold [W] fills, the scene opens |
| `groovy-lamp.gif` | 7.1 s | For modpack makers: the redstone lamp scene from the GroovyScript example in SCRIPTING.md |
| `showcase-village.gif` | 9.8 s | For mod authors: Village & Pillage campfire lit, Buzzy Bees |
| `showcase-trails-nether.gif` | 7.8 s | For mod authors: Trails & Tales cherry grove, Nether Update |
| `showcase-aquatic-wild.gif` | 7.8 s | spare: Update Aquatic and Wild Update, for the gallery |

Remake them: `gradlew runClient -Pselftest=gif` with the backport dev jars and the GroovyScript run jars
(see the self-test line in the project notes), then `python -I tools/make_gifs.py`. Rebuild without
`-Pselftest` afterwards.

The showcase scene is a dev-only scene (`src/selftest`, schematic in `eclipse/ponder/`); the released mod
does not contain it.
