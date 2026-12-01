package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.script.ScriptOverlay;

import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

/** Colors: "white", "black", "red", "green", "blue", "slow", "medium", "fast", "input", "output". */
@ZenRegister
@ZenClass("mods.ponder.SceneOverlay")
public class ZenOverlay {

	private final ScriptOverlay overlay;

	ZenOverlay(ScriptOverlay overlay) {
		this.overlay = overlay;
	}

	@ZenMethod
	public ZenText showText(int duration) {
		return new ZenText(overlay.showText(duration));
	}

	@ZenMethod
	public ZenText showOutlineWithText(int[] selection, int duration) {
		return new ZenText(overlay.showOutlineWithText(selection, duration));
	}

	@ZenMethod
	public ZenInput showControls(double[] position, String pointing, int duration) {
		return new ZenInput(overlay.showControls(position, pointing, duration));
	}

	@ZenMethod
	public void showOutline(String color, String slot, int[] selection, int duration) {
		overlay.showOutline(color, slot, selection, duration);
	}

	@ZenMethod
	public void chaseBoundingBoxOutline(String color, String slot, double[] box, int duration) {
		overlay.chaseBoundingBoxOutline(color, slot, box, duration);
	}

	@ZenMethod
	public void showLine(String color, double[] start, double[] end, int duration) {
		overlay.showLine(color, start, end, duration);
	}

	@ZenMethod
	public void showBigLine(String color, double[] start, double[] end, int duration) {
		overlay.showBigLine(color, start, end, duration);
	}

	@ZenMethod
	public void showCenteredScrollInput(int[] pos, String side, int duration) {
		overlay.showCenteredScrollInput(pos, side, duration);
	}
}
