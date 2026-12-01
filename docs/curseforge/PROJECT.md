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

Upload in the Media tab, then link them in the description:

- `eclipse/screenshots/ponder-showcase-*.png` (a scene in progress)
- `eclipse/screenshots/ponder-index.png` (the index)
- a tooltip with "Hold [W] to Ponder" (needs a new screenshot)
