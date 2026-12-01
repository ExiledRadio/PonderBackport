# Ponder Backport

**Create's Ponder for 1.12.2: hold [W] on an item to watch animated scenes that explain it.**

![The backport showcase scene](https://media.forgecdn.net/attachments/2310/421/showcase-finale-v2-gif.gif)

An unofficial port of [Ponder](https://github.com/Creators-of-Create/Ponder), the scene system from Create. It is a library: on its own it adds no scenes. Mods add scenes with a Java API that matches modern Ponder's, and modpacks add them with GroovyScript or CraftTweaker.

> 💬 **[Join the Discord](https://discord.gg/kxQvMDJBTN)** for bug reports and questions.

***

## For players

![Hold W to Ponder](https://media.forgecdn.net/attachments/2310/442/hold-to-ponder-day-gif.gif)

*   Items with scenes show **Hold [W] to Ponder** in their tooltip. Hold the key to open their scenes. The key can be rebound under Controls.
*   Works in any screen that shows item tooltips, JEI and HEI included.
*   The scene screen has modern Ponder's controls: previous and next scene, replay, identify mode to name any block in the scene, a progress bar you can click to seek, and Comfy Reading, which slows scenes while text is on screen.
*   `/ponder` opens the index of every scene. `/ponder <item>` opens one item's scenes.
*   Client side. Safe to install on a server, where it does nothing.

***

## For modpack makers

![A scene from a GroovyScript script](https://media.forgecdn.net/attachments/2310/423/groovy-lamp-v2-gif.gif)

*   Scenes from **GroovyScript** or **CraftTweaker**, shaped like PonderJS: pick an item, give the scene an id, a title and a schematic, and write it as a function.
*   `/ponder export <name> <x1> <y1> <z1> <x2> <y2> <z2>` saves a region of your world as a scene's schematic. No size limit; tile entity data is kept in single player.
*   The `ponder/` folder in the game directory always loads as a resource pack, for schematics and translations.
*   `editingMode` in `config/ponder-client.cfg` reloads scenes each time the screen opens, shows block coordinates and copies a clicked block's position.
*   `/ponder lang modpack` writes every scene's English text to a ready-to-translate lang file.
*   `/ponder reload` re-reads everything. With GroovyScript, `/gs reload` rebuilds the scenes too.

Guide: [SCRIPTING.md](https://github.com/ExiledRadio/PonderBackport/blob/main/docs/SCRIPTING.md)

***

## For mod authors

![Village & Pillage and Buzzy Bees](https://media.forgecdn.net/attachments/2310/424/showcase-village-v2-gif.gif) ![Trails & Tales and the Nether Update](https://media.forgecdn.net/attachments/2310/425/showcase-trails-nether-v2-gif.gif)

*   The API mirrors `net.createmod.ponder.api`: `PonderPlugin`, `SceneBuilder`, `SceneBuildingUtil`, storyboards, tags and shared text, with the same names and call order. Most modern scene code copies across with 1.12's type names (`IBlockState`, `Vec3d`, `EnumFacing`).
*   Schematics are vanilla structure-block `.nbt` files at `assets/<modid>/ponder/`.
*   English text comes from your code, so no lang file is needed. Translations use modern Ponder's keys in `.lang` files.
*   A 1.12 extra: scenes can be limited to one item metadata.

***

## Requirements

*   Minecraft 1.12.2, Forge 14.23.5
*   Optional: GroovyScript, CraftTweaker

***

## Credits

Ponder is by **The Create Team** (MIT). This port follows its structure and uses its GUI textures. The scripting design follows **PonderJS** by Almost Reliable (MIT). Not affiliated with or supported by either.
