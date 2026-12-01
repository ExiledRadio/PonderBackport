package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.script.ScriptPonder;

import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

/**
 * {@code mods.ponder.Ponder} in CraftTweaker, shaped like PonderJS:
 *
 * <pre>
 * import mods.ponder.Ponder;
 * import mods.ponder.Scene;
 * import mods.ponder.SceneUtil;
 *
 * Ponder.create(&lt;minecraft:piston&gt;).scene("piston_intro", "Pistons", "modpack:piston",
 *     function(scene as Scene, util as SceneUtil) {
 *         scene.showBasePlate();
 *         scene.idle(10);
 *         scene.world.showSection([1, 1, 2], "down");
 *         scene.text(60, "Pistons push blocks", [1.5, 2.0, 2.5]).placeNearTarget();
 *     });
 * </pre>
 *
 * Only loaded by CraftTweaker's @ZenRegister scan, so nothing here runs without CraftTweaker.
 */
@ZenRegister
@ZenClass("mods.ponder.Ponder")
public class ZenPonder {

	@ZenMethod
	public static ZenPonderBuilder create(IItemStack... items) {
		ZenPonderBuilder builder = new ZenPonderBuilder(ScriptPonder.create((Object[]) CraftTweakerMC.getItemStacks(items)));
		ScriptPonder.apply();
		return builder;
	}

	@ZenMethod
	public static void removeScenes(IItemStack... items) {
		ScriptPonder.removeScenes((Object[]) CraftTweakerMC.getItemStacks(items));
		ScriptPonder.apply();
	}

	@ZenMethod
	public static void createTag(String id, IItemStack icon, String title, String description, IItemStack... items) {
		ScriptPonder.createTag(id, CraftTweakerMC.getItemStack(icon), title, description,
			(Object[]) CraftTweakerMC.getItemStacks(items));
		ScriptPonder.apply();
	}

	@ZenMethod
	public static ZenTagBuilder tag(String id) {
		return new ZenTagBuilder(ScriptPonder.tag(id));
	}

	@ZenMethod
	public static void addToTag(String tag, IItemStack... items) {
		ScriptPonder.addToTag(tag, (Object[]) CraftTweakerMC.getItemStacks(items));
		ScriptPonder.apply();
	}
}
