package com.exiledradio.ponder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = Ponder.MOD_ID, name = Ponder.NAME, version = Ponder.VERSION, acceptableRemoteVersions = "*",
	acceptedMinecraftVersions = "[1.12.2]")
public class Ponder {

	public static final String MOD_ID = "ponder";
	public static final String NAME = "Ponder Backport";
	public static final String VERSION = "@VERSION@";
	public static final Logger LOGGER = LogManager.getLogger(NAME);

	/** Namespace for scenes, tags and schematics that scripts and pack folders add without one. */
	public static final String PACK_NAMESPACE = "modpack";

	@SidedProxy(clientSide = "com.exiledradio.ponder.client.ClientProxy",
		serverSide = "com.exiledradio.ponder.CommonProxy")
	public static CommonProxy proxy;

	public Ponder() {
		// The pack folder must be added before the startup resource reload, which runs before pre-init.
		if (net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide().isClient())
			com.exiledradio.ponder.client.PackFolder.addEarly();
	}

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		proxy.preInit(event);
	}

	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		proxy.init(event);
	}

	@Mod.EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		proxy.postInit(event);
	}

	@Mod.EventHandler
	public void loadComplete(FMLLoadCompleteEvent event) {
		proxy.loadComplete(event);
	}
}
