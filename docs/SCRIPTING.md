# Ponder scenes from scripts

Modpacks add Ponder scenes with **GroovyScript** or **CraftTweaker**. Both work like
[PonderJS](https://github.com/AlmostReliable/ponderjs) for KubeJS: you pick items, give each scene an
id, a title and a schematic, and write the scene as a function.

## Files

| What | Where |
|---|---|
| Schematics | `ponder/assets/modpack/ponder/<name>.nbt` in the game folder. Save one with `/ponder export <name> <x1> <y1> <z1> <x2> <y2> <z2>` (single player keeps tile entity data). |
| Translations | `ponder/assets/modpack/lang/<language>.lang`. `/ponder lang modpack` writes every English line to `ponder/generated/modpack/en_us.lang`. |
| Default schematic | `ponder:basic`, a 5x5 stone plate, used when a scene names none. |

Ids without a namespace use `modpack`: scene `lamp_intro` is `modpack:lamp_intro`, schematic `lamp` is
`ponder/assets/modpack/ponder/lamp.nbt`.

While writing scenes, turn on `editingMode` in `config/ponder-client.cfg`. Scenes and schematics then
reload every time a Ponder screen opens, the scene shows block coordinates, and in identify mode (Q)
clicking a block copies its coordinates.

## Values

Wherever a scene method takes a game value, scripts can pass:

| Value | Write it as |
|---|---|
| Position | `[x, y, z]` |
| Selection | `[x, y, z]` for one block, `[x1, y1, z1, x2, y2, z2]` for a box |
| Point in the scene | `[x, y, z]` with decimals, e.g. `[2.5, 2.0, 2.5]` (the top center of block 2,1,2) |
| Direction | `"down"`, `"up"`, `"north"`, `"south"`, `"west"`, `"east"` |
| Block state | `"minecraft:lever[facing=up_x,powered=true]"` |
| Color | `"white"`, `"black"`, `"red"`, `"green"`, `"blue"`, `"slow"`, `"medium"`, `"fast"`, `"input"`, `"output"` |
| Speech bubble direction | `"up"`, `"down"`, `"left"`, `"right"` |

## GroovyScript

Put scripts in the `postInit` loader (the default). `/gs reload` rebuilds the scenes.

```groovy
mods.ponder.createTag('modpack:lighting', item('minecraft:redstone_lamp'), 'Lighting',
    'Blocks that give off light', item('minecraft:redstone_lamp'), item('minecraft:torch'))

mods.ponder.create(item('minecraft:redstone_lamp'))
    .tag('modpack:lighting')
    .scene('lamp_intro', 'Redstone Lamps', 'modpack:lamp') { scene, util ->
        scene.showBasePlate()
        scene.idle(10)
        scene.world.showSection([2, 1, 2], 'down')
        scene.idle(10)
        scene.text(60, 'Lamps light up when powered', [2.5, 2, 2.5]).placeNearTarget().attachKeyFrame()
        scene.idle(70)
        scene.world.modifyBlockProperty([1, 1, 2], 'powered', 'true')
        scene.world.toggleRedstonePower([2, 1, 2])
        scene.idle(40)
    }
```

The closure always takes two parameters, `scene` and `util`. `util` is the Java `SceneBuildingUtil`
(`util.grid().at(x, y, z)`, `util.select().fromTo(...)`, `util.vector().topOf(...)`), and
`scene.raw` is the Java `SceneBuilder` for anything not listed below.

## CraftTweaker

```zenscript
import mods.ponder.Ponder;
import mods.ponder.Scene;
import mods.ponder.SceneUtil;

Ponder.create(<minecraft:observer>).scene("observer_intro", "Observers", "modpack:observer",
    function(scene as Scene, util as SceneUtil) {
        scene.showBasePlate();
        scene.idle(10);
        scene.world.showSection([2, 1, 2], "down");
        scene.idle(10);
        scene.text(60, "Observers notice changes", util.topOf(2, 1, 2)).placeNearTarget();
        scene.idle(70);
    });

Ponder.createTag("modpack:machines", <minecraft:observer>, "Machines", "Blocks that do work", <minecraft:observer>);
```

Write decimal points (`[2.5, 2.0, 2.5]`) so ZenScript reads a point as numbers with decimals.
CraftTweaker has no reload for these; restart the game after editing a script, or keep scene logic in
GroovyScript while iterating.

`SceneUtil`: `at(x, y, z)`, `fromTo(x1, y1, z1, x2, y2, z2)`, `topOf(x, y, z)`, `centerOf(x, y, z)`,
`blockSurface(x, y, z, face)`, `vec(x, y, z)`.

## Top level

| GroovyScript `mods.ponder.` / CraftTweaker `Ponder.` | |
|---|---|
| `create(items...)` | Starts scenes for these items. Returns a builder with `tag(tagIds...)` (tags that flash) and `scene(id, title, [schematic], function)`, chainable. |
| `createTag(id, icon, title, description, items...)` | A tag in the index with these items. |
| `tag(id)` | A tag builder: `title`, `description`, `icon`, `items`, `noIndex`, `addIconToItems`, `register()`. |
| `addToTag(tag, items...)` | Adds items to any tag, including a mod's. |
| `removeScenes(items...)` | Removes every scene of these items, from any mod, before adding the pack's. |

## Scene

| Method | |
|---|---|
| `showBasePlate()` | Fades in the base plate. |
| `showStructure([height])` | Fades in everything above the plate. |
| `configureBasePlate(x, z, size)`, `scaleSceneView(f)`, `setSceneOffsetY(y)`, `removeShadow()` | Framing. |
| `idle(ticks)`, `idleSeconds(s)` | Waits; animations keep running. |
| `text(duration, text, [point])` | A text box, optionally pointing at a point. Returns a text builder. |
| `sharedText(duration, key, [point])` | Text from a lang key `modpack.ponder.shared.<key>`. |
| `showControls(duration, point, bubbleDirection)` | A mouse/item hint; chain `rightClick()`, `leftClick()`, `scroll()`, `whileSneaking()`, `whileCTRL()`, `withItem(item)`. |
| `rotateCameraY(degrees)` | Turns the camera. |
| `addKeyframe()`, `addLazyKeyframe()` | Progress bar markers. |
| `markAsFinished()`, `setNextUpEnabled(bool)` | End handling. |
| `playSound(id, [volume], [pitch])` | e.g. `"minecraft:block.lever.click"`. |
| `world`, `overlay` | Below. GroovyScript also has `effects`, `special`, `raw`. CraftTweaker has `indicateRedstone(pos)`, `indicateSuccess(pos)`, `movePointOfInterest(point)`. |

Text builders: `text`, `colored(color)`, `pointAt(point)`, `placeNearTarget()`, `attachKeyFrame()`,
`independent([y])`.

## World

| Method | |
|---|---|
| `showSection(selection, direction)` / `hideSection(...)` | Fade blocks in or out. |
| `showIndependentSection(selection, direction)` | Returns a section you can `moveSection(section, offset, ticks)`, `rotateSection(section, x, y, z, ticks)`, `hideIndependentSection(section, direction)`. |
| `showIndependentSectionImmediately(selection)`, `makeSectionIndependent(selection)`, `showSectionAndMerge(selection, direction, section)` | |
| `setBlock(pos, state, [particles])`, `setBlocks(selection, state, [particles])`, `replaceBlocks(...)`, `destroyBlock(pos)` | CraftTweaker also has `setBlockState(pos, <blockstate:...>)`. |
| `modifyBlockProperty(selection, property, value)`, `cycleBlockProperty(pos, property)`, `toggleRedstonePower(selection)` | |
| `incrementBlockBreakingProgress(pos)` | Ten calls break the block. |
| `restoreBlocks(selection)` | Back to the schematic. |
| `modifyTileEntityNBT(selection, "{SNBT}")` | Merges NBT into tile entities. |
| `createEntity(id, point, ["{SNBT}"])`, `createItemEntity(point, motion, item)`, `removeEntity(entity)` | |

GroovyScript also takes closures: `modifyBlock(pos, { state -> state }, particles)`,
`modifyBlocks(selection, { state -> ... }, particles)`, `modifyEntity(entity, { e -> ... })`,
`modifyTileEntityNBT(selection, { nbt -> ... })`.

## Overlay

`showText(duration)`, `showOutlineWithText(selection, duration)`, `showControls(point, bubbleDirection,
duration)`, `showOutline(color, slot, selection, duration)`, `chaseBoundingBoxOutline(color, slot,
[x1, y1, z1, x2, y2, z2], duration)`, `showLine(color, from, to, duration)`, `showBigLine(...)`,
`showCenteredScrollInput(pos, side, duration)`.

## Errors

A scene whose script throws still opens and shows the error in red, and the full error goes to the log.
