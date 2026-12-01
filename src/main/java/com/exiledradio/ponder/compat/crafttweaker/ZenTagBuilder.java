package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.script.ScriptPonder;

import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.ponder.TagBuilder")
public class ZenTagBuilder {

	private final ScriptPonder.TagBuilder builder;

	ZenTagBuilder(ScriptPonder.TagBuilder builder) {
		this.builder = builder;
	}

	@ZenMethod
	public ZenTagBuilder title(String title) {
		builder.title(title);
		return this;
	}

	@ZenMethod
	public ZenTagBuilder description(String description) {
		builder.description(description);
		return this;
	}

	@ZenMethod
	public ZenTagBuilder icon(IItemStack item) {
		builder.icon(CraftTweakerMC.getItemStack(item));
		return this;
	}

	@ZenMethod
	public ZenTagBuilder items(IItemStack... items) {
		builder.items((Object[]) CraftTweakerMC.getItemStacks(items));
		return this;
	}

	@ZenMethod
	public ZenTagBuilder noIndex() {
		builder.noIndex();
		return this;
	}

	@ZenMethod
	public ZenTagBuilder addIconToItems() {
		builder.addIconToItems();
		return this;
	}

	@ZenMethod
	public void register() {
		builder.register();
		ScriptPonder.apply();
	}
}
