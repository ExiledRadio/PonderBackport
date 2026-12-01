package com.exiledradio.ponder;

import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/** Ponder does nothing on a dedicated server; scripts may still call its script API there. */
public class CommonProxy {

	public void preInit(FMLPreInitializationEvent event) {
	}

	public void init(FMLInitializationEvent event) {
	}

	public void postInit(FMLPostInitializationEvent event) {
	}

	public void loadComplete(FMLLoadCompleteEvent event) {
	}

	/** After scripts changed their scenes; only the client has scenes to rebuild. */
	public void reloadScenes() {
	}
}
