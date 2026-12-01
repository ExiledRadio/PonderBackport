package com.exiledradio.ponder;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = Ponder.MOD_ID, name = "ponder-client")
@Mod.EventBusSubscriber(modid = Ponder.MOD_ID)
public class PonderConfig {

	@Config.Comment("Show \"Hold [W] to Ponder\" on items that have scenes.")
	public static boolean enableTooltips = true;

	@Config.Comment("Slow scenes down while text is on screen.")
	public static boolean comfyReading = false;

	@Config.Comment({"For scene authors: recompile scenes and schematics every time a Ponder screen opens,",
		"show block coordinates in the scene, and copy coordinates to the clipboard in identify mode.",
		"Code text is shown instead of lang files."})
	public static boolean editingMode = false;

	@Config.Comment("Register the built-in example scenes for a few vanilla blocks.")
	@Config.RequiresMcRestart
	public static boolean exampleScenes = false;

	public static void setComfyReading(boolean value) {
		comfyReading = value;
		ConfigManager.sync(Ponder.MOD_ID, Config.Type.INSTANCE);
	}

	@SubscribeEvent
	public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
		if (event.getModID().equals(Ponder.MOD_ID))
			ConfigManager.sync(Ponder.MOD_ID, Config.Type.INSTANCE);
	}
}
