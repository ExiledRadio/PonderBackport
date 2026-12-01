package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.api.element.InputElementBuilder;

import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.ponder.SceneInput")
public class ZenInput {

	private final InputElementBuilder input;

	ZenInput(InputElementBuilder input) {
		this.input = input;
	}

	@ZenMethod
	public ZenInput leftClick() {
		input.leftClick();
		return this;
	}

	@ZenMethod
	public ZenInput rightClick() {
		input.rightClick();
		return this;
	}

	@ZenMethod
	public ZenInput scroll() {
		input.scroll();
		return this;
	}

	@ZenMethod
	public ZenInput whileSneaking() {
		input.whileSneaking();
		return this;
	}

	@ZenMethod
	public ZenInput whileCTRL() {
		input.whileCTRL();
		return this;
	}

	@ZenMethod
	public ZenInput withItem(IItemStack stack) {
		input.withItem(CraftTweakerMC.getItemStack(stack));
		return this;
	}
}
