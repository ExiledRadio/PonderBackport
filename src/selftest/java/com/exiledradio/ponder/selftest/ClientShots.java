package com.exiledradio.ponder.selftest;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import org.apache.commons.io.FileUtils;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.content.ExampleScenes;
import com.exiledradio.ponder.foundation.ui.PonderIndexScreen;
import com.exiledradio.ponder.foundation.ui.PonderUI;
import com.exiledradio.ponder.foundation.ui.ScreenOpener;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Dev-only (compiled with -Pselftest): loads a flat world, opens the example scenes and saves
 * screenshots at points of their timelines to run/screenshots/ponder-*.png, then quits.
 */
public class ClientShots {

	private static final String WORLD = "ponder-selftest";

	private final List<BooleanSupplier> steps = new ArrayList<>();
	private final List<String> names = new ArrayList<>();
	private int step = -1;
	private int wait;
	private String shot;
	private int shotFrames;
	private int pass, fail;

	public static void start() {
		if (Boolean.getBoolean("ponder.gif")) {
			GifClips.start();
			return;
		}
		ClientShots shots = new ClientShots();
		shots.build();
		MinecraftForge.EVENT_BUS.register(shots);
	}

	private void add(String shotName, BooleanSupplier step) {
		names.add(shotName);
		steps.add(step);
	}

	private void waitTicks(int ticks) {
		int[] left = {ticks};
		add(null, () -> --left[0] <= 0);
	}

	private void check(String what, boolean ok, Object detail) {
		if (ok)
			pass++;
		else
			fail++;
		Ponder.LOGGER.info("PONDER SELFTEST {} {} ({})", ok ? "PASS" : "FAIL", what, detail);
	}

	private void build() {
		Minecraft mc = Minecraft.getMinecraft();
		add(null, () -> mc.currentScreen instanceof GuiMainMenu);
		add(null, () -> {
			try {
				FileUtils.deleteDirectory(new File(mc.gameDir, "saves/" + WORLD));
			} catch (Exception e) {
				Ponder.LOGGER.warn("delete world", e);
			}
			WorldSettings settings = new WorldSettings(1L, GameType.CREATIVE, false, false, WorldType.FLAT);
			mc.launchIntegratedServer(WORLD, WORLD, settings);
			return true;
		});
		add(null, () -> mc.world != null && mc.player != null);
		waitTicks(60);
		add(null, () -> {
			if (!PonderIndex.getSceneAccess().doScenesExistFor(new ItemStack(Blocks.PISTON)))
				PonderIndex.addPlugin(new ExampleScenes());
			check("piston has scenes", PonderIndex.getSceneAccess().doScenesExistFor(new ItemStack(Blocks.PISTON)), "");
			check("stone has none", !PonderIndex.getSceneAccess().doScenesExistFor(new ItemStack(Blocks.STONE)), "");
			mc.displayGuiScreen(new GuiInventory(mc.player));
			return true;
		});
		waitTicks(5);
		add(null, () -> {
			List<String> tip = new ItemStack(Blocks.PISTON).getTooltip(mc.player, ITooltipFlag.TooltipFlags.NORMAL);
			// first call only tracks the stack; the line shows from the second
			tip = new ItemStack(Blocks.PISTON).getTooltip(mc.player, ITooltipFlag.TooltipFlags.NORMAL);
			boolean has = tip.stream().anyMatch(l -> l.contains("Ponder"));
			check("piston tooltip has the hold-to-ponder line", has, tip);
			ScreenOpener.transitionTo(PonderUI.of(new ItemStack(Blocks.PISTON)));
			return true;
		});
		int prev = 0;
		for (int t : new int[] {8, 30, 95, 125, 126, 127, 128, 140, 230, 300}) {
			waitTicks(t - prev);
			prev = t;
			add("piston-" + t, () -> true);
			if (t == 140)
				add(null, () -> {
					checkSettledFades();
					return true;
				});
		}
		add(null, () -> {
			ScreenOpener.transitionTo(PonderUI.of(new ItemStack(Blocks.LEVER)));
			return true;
		});
		prev = 0;
		for (int t : new int[] {20, 30, 60}) {
			waitTicks(t - prev);
			prev = t;
			add("lever-" + t, () -> true);
		}
		showcase();
		scriptScene("groovy", Blocks.REDSTONE_LAMP, new int[] {25, 75});
		scriptScene("crafttweaker", Blocks.OBSERVER, new int[] {35});
		add(null, () -> {
			ScreenOpener.transitionTo(new PonderIndexScreen());
			return true;
		});
		waitTicks(20);
		add("index", () -> true);
		add(null, () -> {
			PonderUI.closeAll();
			Ponder.LOGGER.info("PONDER SELFTEST DONE pass={} fail={}", pass, fail);
			mc.shutdown();
			return true;
		});
	}

	/** Sections that finished fading in must not keep interpolating between frames (jitter). */
	private void checkSettledFades() {
		Minecraft mc = Minecraft.getMinecraft();
		if (!(mc.currentScreen instanceof PonderUI))
			return;
		int sections = 0, moving = 0;
		for (Object e : ((PonderUI) mc.currentScreen).getActiveScene().getElements()) {
			if (!(e instanceof com.exiledradio.ponder.foundation.element.AnimatedSceneElementBase))
				continue;
			try {
				java.lang.reflect.Field f = com.exiledradio.ponder.foundation.element.AnimatedSceneElementBase.class
					.getDeclaredField("fade");
				f.setAccessible(true);
				com.exiledradio.ponder.util.LerpedFloat fade = (com.exiledradio.ponder.util.LerpedFloat) f.get(e);
				if (!((com.exiledradio.ponder.api.element.PonderElement) e).isVisible())
					continue;
				sections++;
				if (Math.abs(fade.getValue(0) - fade.getValue(1)) > 1e-4f)
					moving++;
			} catch (ReflectiveOperationException ex) {
				throw new RuntimeException(ex);
			}
		}
		check("piston scene: every shown section has settled (" + sections + " sections)", moving == 0, moving + " still interpolating");
	}

	/** The backport family showcase, when the backports are in the dev run. */
	private void showcase() {
		boolean[] present = {false};
		add(null, () -> {
			if (!net.minecraftforge.fml.common.Loader.isModLoaded("villagerbackport")) {
				Ponder.LOGGER.info("PONDER SELFTEST SKIP showcase (backports not installed)");
				return true;
			}
			PonderIndex.addPlugin(new BackportShowcase());
			net.minecraft.item.Item item = net.minecraft.item.Item.REGISTRY.getObject(BackportShowcase.CAMPFIRE);
			present[0] = item != null && PonderIndex.getSceneAccess().doScenesExistFor(new ItemStack(item));
			check("backport showcase registered", present[0], item);
			if (present[0])
				ScreenOpener.transitionTo(PonderUI.of(new ItemStack(item)));
			return true;
		});
		int prev = 0;
		for (int t : new int[] {20, 50, 100, 150, 220, 290, 360, 430, 500, 560}) {
			int[] left = {t - prev};
			prev = t;
			add(null, () -> !present[0] || --left[0] <= 0);
			add("showcase-" + t, () -> true);
		}
	}

	/** A scene a script added; only checked when that script engine is installed. */
	private void scriptScene(String name, net.minecraft.block.Block block, int[] times) {
		boolean[] present = {false};
		add(null, () -> {
			String mod = name.equals("groovy") ? "groovyscript" : "crafttweaker";
			if (!net.minecraftforge.fml.common.Loader.isModLoaded(mod)) {
				Ponder.LOGGER.info("PONDER SELFTEST SKIP {} scene ({} not installed)", name, mod);
				return true;
			}
			present[0] = PonderIndex.getSceneAccess().doScenesExistFor(new ItemStack(block));
			check(name + " script scene registered for " + block.getRegistryName(), present[0], "");
			if (present[0])
				ScreenOpener.transitionTo(PonderUI.of(new ItemStack(block)));
			return true;
		});
		int prev = 0;
		for (int t : times) {
			int wait = t - prev;
			prev = t;
			int[] left = {wait};
			add(null, () -> !present[0] || --left[0] <= 0);
			String shotName = name + "-" + t;
			add(shotName, () -> true);
		}
	}

	@SubscribeEvent
	public void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || shot != null)
			return;
		if (step < 0 || stepDone) {
			step++;
			stepDone = false;
		}
		if (step >= steps.size())
			return;
		try {
			if (steps.get(step).getAsBoolean()) {
				stepDone = true;
				if (names.get(step) != null) {
					shot = names.get(step);
					shotFrames = 0;
				}
			}
		} catch (RuntimeException e) {
			Ponder.LOGGER.error("PONDER SELFTEST step {} threw", step, e);
			fail++;
			stepDone = true;
		}
	}

	private boolean stepDone;

	@SubscribeEvent
	public void onRender(TickEvent.RenderTickEvent event) {
		if (event.phase != TickEvent.Phase.END || shot == null)
			return;
		if (++shotFrames < 2)
			return;
		Minecraft mc = Minecraft.getMinecraft();
		ScreenShotHelper.saveScreenshot(mc.gameDir, "ponder-" + shot + ".png", mc.displayWidth, mc.displayHeight,
			mc.getFramebuffer());
		Ponder.LOGGER.info("PONDER SHOT {} ({})", shot,
			mc.currentScreen == null ? "none" : mc.currentScreen.getClass().getSimpleName());
		shot = null;
	}
}
