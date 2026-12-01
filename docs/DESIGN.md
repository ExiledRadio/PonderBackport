# Ponder Backport: design

An unofficial 1.12.2 (Forge 14.23.5) port of Create's **Ponder**: hold **[W]** on an item's tooltip
to open animated, scripted scenes that explain it. Ported from the standalone Ponder library
(`Creators-of-Create/Ponder`, branch `mc1.21.1/dev`, MIT, The Create Team). PonderJS
(`AlmostReliable/ponderjs`, MIT) is the model for the modpack scripting side.

Goal: a mod author or pack maker who knows modern Ponder should be able to write a 1.12 scene
with the same names, the same call order and the same file layout, and copy most scene code
across with only type renames (`BlockState` → `IBlockState`, `Vec3` → `Vec3d`, `Direction` →
`EnumFacing`).

## 1. Identity

| | |
|---|---|
| Mod id | `ponder` (same as modern Ponder, so asset paths and UI lang keys match: `ponder.ui.*`, `assets/ponder/textures/gui/widgets.png`) |
| Name | Ponder Backport |
| Package | `com.exiledradio.ponder` |
| Public API | `com.exiledradio.ponder.api.*`, laid out like `net.createmod.ponder.api.*` |
| Sides | Client does all the work. Safe on a server (no-op), so modpacks can ship one mod list and scripts can call it on both sides. |
| License | MIT, crediting The Create Team (Ponder) and Almost Reliable (PonderJS) |

## 2. Registration API (mirrors modern Ponder 1:1)

```java
// in your mod's client proxy, any time before post-init ends
PonderIndex.addPlugin(new MyPonderPlugin());

public class MyPonderPlugin implements PonderPlugin {
    public String getModId() { return "mymod"; }

    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<Item> h = helper.withKeyFunction(Item::getRegistryName);
        h.forComponents(MyItems.GEAR)
         .addStoryBoard("gear/intro", MyScenes::intro, MyTags.KINETICS)
         .addStoryBoard("gear/speed", MyScenes::speed);
    }

    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag("kinetics").item(MyItems.GEAR).title("Kinetics")
              .description("Things that spin").addToIndex().register();
        helper.withKeyFunction(Item::getRegistryName).addToTag(MyTags.KINETICS).add(MyItems.GEAR);
    }
}

// a storyboard
public static void intro(SceneBuilder scene, SceneBuildingUtil util) {
    scene.title("gear_intro", "Using gears");
    scene.configureBasePlate(0, 0, 5);
    scene.showBasePlate();
    scene.idle(10);
    scene.world().showSection(util.select().position(2, 1, 2), EnumFacing.DOWN);
    scene.idle(10);
    scene.overlay().showText(60).text("This is a gear").pointAt(util.vector().topOf(2, 1, 2))
         .placeNearTarget().attachKeyFrame();
    scene.idle(70);
}
```

Interfaces kept with modern names and methods: `PonderPlugin`, `PonderSceneRegistrationHelper`,
`PonderTagRegistrationHelper`, `MultiSceneBuilder`, `StoryBoardEntry` (orderBefore/After,
highlightTag), `TagBuilder`, `SharedTextRegistrationHelper`, `IndexExclusionHelper`,
`PonderStoryBoard`, `SceneBuilder` (+ `world()`, `overlay()`, `effects()`, `special()`,
`debug()`), `SceneBuildingUtil` (`select()`, `vector()`, `grid()`), `Selection`, `ElementLink`,
`TextElementBuilder`, `InputElementBuilder`, `PonderPalette`, `Pointing`, `ParticleEmitter`.

A scene's "component" is an item registry name. Meta-specific scenes (wool colors, ore
variants) are a 1.12 need modern Ponder doesn't have: `StoryBoardEntry`s can carry an optional
`metadata` (default: any), matched against the hovered stack.

## 3. Files a scene uses

| What | Where | Same as modern? |
|---|---|---|
| Schematic | `assets/<ns>/ponder/<path>.nbt` (vanilla structure-block format, gzip) | yes |
| Scene text | `assets/<ns>/lang/<lang>.lang`, keys `<ns>.ponder.<sceneId>.header`, `.text_1`, ... | same keys, `.lang` instead of `.json` |
| Tag text | `<ns>.ponder.tag.<tag>` and `.description` | yes |
| Shared text | `<ns>.ponder.shared.<key>` | yes |

**English defaults need no lang file.** The text given in code (`text("...")`, `title(...)`) is
used whenever the key is missing from the current language. Modern Ponder needs datagen for this;
here `/ponder lang <namespace>` writes a ready-to-translate `en_us.lang` from the registered
defaults instead.

Pack resources live in `<game>/ponder/` (a folder resource pack added at mod construction:
`ponder/assets/<ns>/ponder/*.nbt`, `ponder/assets/<ns>/lang/*.lang`), like `kubejs/assets`.
It can also override any mod's schematics and text.

## 4. Modpack path (the PonderJS equivalent)

PonderJS:
```js
Ponder.registry(event => {
  event.create("minecraft:stone").scene("stone_intro", "Stone", "kubejs:stone", (scene, util) => {
    scene.showBasePlate(); scene.idle(10);
    scene.text(60, "Hello", [2.5, 2, 2.5]);
  });
});
Ponder.tags(event => { event.createTag("kubejs:rocks", "minecraft:stone", "Rocks", "Rocky things", ["minecraft:stone"]); });
```

1.12 has two script engines in common use, and both get the same shape:

- **GroovyScript** (closures, closest to JS): `mods.ponder.registry { event -> event.create(item('minecraft:stone')).scene('stone_intro', 'Stone', 'modpack:stone') { scene, util -> ... } }`. Groovy can call the Java API directly; the binding adds PonderJS's shortcuts and hooks `/gs reload`.
- **CraftTweaker** (ZenScript): `mods.ponder.Ponder.create(<minecraft:stone>).scene("stone_intro", "Stone", "modpack:stone", function(scene as SceneBuilder, util as SceneBuildingUtil) { ... });`. Positions as `[x, y, z]` arrays, like PonderJS.

Both use PonderJS's convenience methods (`scene.text(duration, text, pos)`, `scene.showStructure()`,
`scene.playSound(...)`, `world.showSection([x,y,z], facing)`), and the default namespace for bare
ids is `modpack`.

Pack-maker tools:
- `/ponder export <name> <x1 y1 z1> <x2 y2 z2>`: saves a region as `ponder/assets/modpack/ponder/<name>.nbt` (no 32³ structure-block limit, keeps tile entity data).
- Editing mode (config): coordinate grid in the scene, click a block to copy `util.grid().at(x, y, z)`, shift-click for `util.select().position(...)`, right-click after a click for `fromTo(...)`. Scenes and schematics recompile every time the UI opens.
- `/ponder` opens the index, `/ponder <item>` opens an item's scenes, `/ponder reload` re-reads everything.

## 5. Rendering on 1.12

| Modern | 1.12 port |
|---|---|
| `PonderLevel` (`SchematicLevel`) | `PonderWorld extends World`: blocks/tiles in maps, a selection mask, fake light, own entity list, own `ParticleManager`. No `WorldEvent.Load`, no capability attach, single-biome provider, so other mods never see it as a real world. |
| SuperByteBuffer per render type | per `BlockRenderLayer` display list built with `BlockRendererDispatcher.renderBlock` over the masked world; rebuilt on `queueRedraw()` |
| Fade light (light 5→15) | lightmap texture matrix scaled for the section while it draws |
| BlockEntityRenderer | `TileEntityRendererDispatcher.render(te, x, y, z, pt)` with the dispatcher's world swapped to the ponder world for the call |
| Entity rendering | `RenderManager.renderEntity`, world + view angles swapped, shadows off |
| Outliner | own thick-line AABB/line renderer |
| GuiGraphics / PoseStack | `GlStateManager` push/pop, own ortho projection for the scene, `Gui.drawGradientRect`, `RenderItem` |

## 6. UI

`PonderUI` (scene viewer), `PonderTagScreen`, `PonderTagIndexScreen` / `PonderIndexScreen`, with
the modern layout: title streak top-left, tag buttons down the left, nav bar (identify / prev /
close / next / replay / comfy reading) at the bottom with keyboard shortcuts (Q, A, E, D, S),
progress bar with keyframe ticks and seek, "Up next" popup, identify mode with item tooltips,
"Think back" breadcrumb navigation between screens.

Hold-to-ponder: `ItemTooltipEvent` adds the "Hold [W] to Ponder" line / progress bar,
`RenderTooltipEvent.Color` tints the border, the key is a rebindable `KeyBinding` (default W).
Works in any GUI that shows item tooltips, JEI and HEI included.

## 7. Phases

1. **Core** (this branch): API, registry, schematic loader, PonderWorld, scene engine with every
   instruction in §2, PonderUI, hold-W, lang fallback, example scenes for vanilla blocks.
2. **Index + tags**: tag screens, index screen, `/ponder` commands, export, editing mode.
3. **Scripts**: CraftTweaker and GroovyScript bindings, `ponder/` resource folder, docs for pack makers.
4. **Polish**: transitions, comfy reading, sounds, translations (Rule 4 languages), Cleanroom check.
