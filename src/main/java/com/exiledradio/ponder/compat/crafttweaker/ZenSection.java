package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.api.element.WorldSectionElement;

import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;

/** A section shown on its own, for moving, rotating and hiding. */
@ZenRegister
@ZenClass("mods.ponder.SceneSection")
public class ZenSection {

	final ElementLink<WorldSectionElement> link;

	ZenSection(ElementLink<WorldSectionElement> link) {
		this.link = link;
	}
}
