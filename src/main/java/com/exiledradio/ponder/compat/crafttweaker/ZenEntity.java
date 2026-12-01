package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.api.element.EntityElement;

import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;

@ZenRegister
@ZenClass("mods.ponder.SceneEntity")
public class ZenEntity {

	final ElementLink<EntityElement> link;

	ZenEntity(ElementLink<EntityElement> link) {
		this.link = link;
	}
}
