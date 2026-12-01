# Ponder Backport

An **unofficial** 1.12.2 (Forge 14.23.5) port of [Ponder](https://github.com/Creators-of-Create/Ponder), the
"Hold [W] to Ponder" scene system from Create. Hover an item with scenes, hold **W**, and watch animated
scenes that explain it. Mods add scenes through a Java API that mirrors modern Ponder's; modpacks add
them with scripts and a resource folder.

See [docs/DESIGN.md](docs/DESIGN.md) for the full design.

## For mod authors

```java
// client side, before post-init ends
PonderIndex.addPlugin(new MyPonderPlugin());

public class MyPonderPlugin implements PonderPlugin {
    public String getModId() { return "mymod"; }

    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.withKeyFunction(Block::getRegistryName)
              .forComponents(MyBlocks.GEARBOX)
              .addStoryBoard("gearbox/intro", MyScenes::gearbox);   // assets/mymod/ponder/gearbox/intro.nbt
    }
}

public static void gearbox(SceneBuilder scene, SceneBuildingUtil util) {
    scene.title("gearbox", "Using the Gearbox");
    scene.configureBasePlate(0, 0, 5);
    scene.showBasePlate();
    scene.idle(10);
    scene.world().showSection(util.select().position(2, 1, 2), EnumFacing.DOWN);
    scene.idle(10);
    scene.overlay().showText(60).text("Gearboxes pass rotation around corners")
         .pointAt(util.vector().topOf(2, 1, 2)).placeNearTarget().attachKeyFrame();
    scene.idle(70);
}
```

Class and method names follow `net.createmod.ponder.api` (package `com.exiledradio.ponder.api`). The 1.12
types are `IBlockState`, `Vec3d`, `EnumFacing`, `TileEntity` and `World`; `modifyBlockEntity*` also exist
under their modern names.

- **Schematics:** vanilla structure-block `.nbt` files at `assets/<modid>/ponder/<path>.nbt`.
- **Text:** English comes from your code; translations go in `assets/<modid>/lang/<lang>.lang` under
  `<modid>.ponder.<sceneId>.header`, `.text_1`, `.text_2`, ... `/ponder lang <modid>` writes the English file.
- **1.12 extra:** `StoryBoardEntry.forMetadata(meta)` limits a scene to one item metadata.

## For modpack makers

- `/ponder export <name> <x1> <y1> <z1> <x2> <y2> <z2>` saves a region to
  `ponder/assets/modpack/ponder/<name>.nbt` (no size limit, keeps tile entity data in single player).
- The `ponder/` folder in the game directory is always loaded as a resource pack.
- `/ponder` opens the index, `/ponder <item>` an item's scenes, `/ponder reload` re-reads everything.
- `editingMode` in `config/ponder-client.cfg`: coordinates in the scene, click a block in identify mode to
  copy `util.grid().at(x, y, z)`.
- Scenes from scripts with **GroovyScript** or **CraftTweaker**, shaped like PonderJS: see
  [docs/SCRIPTING.md](docs/SCRIPTING.md).

## Credits and license

Ponder is by **The Create Team**, released under the MIT license; this port follows its structure and
reuses its GUI textures. The scripting design follows PonderJS by Almost Reliable (MIT). Both licenses are
in this repository. Not affiliated with or supported by either.
