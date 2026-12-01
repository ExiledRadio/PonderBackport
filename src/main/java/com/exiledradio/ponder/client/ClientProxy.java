package com.exiledradio.ponder.client;

import com.exiledradio.ponder.CommonProxy;
import com.exiledradio.ponder.PonderConfig;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.content.ExampleScenes;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

	@Override
	public void preInit(FMLPreInitializationEvent event) {
		ClientRegistry.registerKeyBinding(PonderKeybinds.PONDER);
		MinecraftForge.EVENT_BUS.register(PonderTooltipHandler.class);
		MinecraftForge.EVENT_BUS.register(ClientScheduler.class);
		PonderIndex.addPlugin(new com.exiledradio.ponder.script.ScriptPlugin());
		if (PonderConfig.exampleScenes)
			PonderIndex.addPlugin(new ExampleScenes());
	}

	@Override
	public void init(FMLInitializationEvent event) {
		ClientCommandHandler.instance.registerCommand(new PonderCommand());
	}

	@Override
	public void reloadScenes() {
		// Scripts call this after every declaration; reload once, on the client thread.
		if (!PonderIndex.isRegistered() || reloadQueued)
			return;
		reloadQueued = true;
		net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(() -> {
			reloadQueued = false;
			PonderIndex.reload();
		});
	}

	private static volatile boolean reloadQueued;

	@Override
	public void loadComplete(FMLLoadCompleteEvent event) {
		// Every mod has had pre-init, init and post-init to add its plugin; registry contents exist now.
		PonderIndex.reload();
		if (Boolean.getBoolean("ponder.selftest")) {
			try {
				Class.forName("com.exiledradio.ponder.selftest.ClientShots").getMethod("start").invoke(null);
			} catch (ReflectiveOperationException e) {
				com.exiledradio.ponder.Ponder.LOGGER.error("Self-test requested but not compiled in (-Pselftest)", e);
			}
		}
	}
}
