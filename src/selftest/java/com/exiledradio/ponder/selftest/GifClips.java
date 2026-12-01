package com.exiledradio.ponder.selftest;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import javax.imageio.ImageIO;

import org.apache.commons.io.FileUtils;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.ui.PonderUI;
import com.exiledradio.ponder.foundation.ui.ScreenOpener;
import com.exiledradio.ponder.util.LerpedFloat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Dev-only (-Pselftest=gif): records frames for the CurseForge GIFs to eclipse/gifframes/. An inventory
 * with the campfire hovered, Hold [W] filling up and opening the backport showcase, the whole showcase,
 * then the GroovyScript lamp scene. frames.csv lists each frame's time, screen and scene time;
 * tools/make_gifs.py cuts the GIFs from it.
 */
public class GifClips {

	private static final String WORLD = "ponder-gif";
	private static final long FRAME_MS = 40;

	private final List<BooleanSupplier> steps = new ArrayList<>();
	private int step = -1;
	private boolean stepDone;

	private boolean recording;
	private String marker = "";
	private long startMs, lastFrameMs;
	private int frame;
	private File dir;
	private PrintWriter csv;
	private final ExecutorService writers = Executors.newFixedThreadPool(4);

	public static void start() {
		GifClips clips = new GifClips();
		clips.build();
		MinecraftForge.EVENT_BUS.register(clips);
	}

	private void waitTicks(int ticks) {
		int[] left = {ticks};
		steps.add(() -> --left[0] <= 0);
	}

	private void build() {
		Minecraft mc = Minecraft.getMinecraft();
		ItemStack campfire = new ItemStack(Item.REGISTRY.getObject(BackportShowcase.CAMPFIRE));
		steps.add(() -> mc.currentScreen instanceof GuiMainMenu);
		steps.add(() -> {
			try {
				FileUtils.deleteDirectory(new File(mc.gameDir, "saves/" + WORLD));
			} catch (Exception e) {
				Ponder.LOGGER.warn("delete world", e);
			}
			// a real terrain spot (seed from -Dponder.gif.seed), not superflat: the inventory clip shows the world around it
			long seed = Long.getLong("ponder.gif.seed", 1L);
			mc.launchIntegratedServer(WORLD, WORLD, new WorldSettings(seed, GameType.SURVIVAL, false, false, WorldType.DEFAULT));
			return true;
		});
		steps.add(() -> mc.world != null && mc.player != null);
		waitTicks(200);
		steps.add(() -> {
			PonderIndex.addPlugin(new BackportShowcase());
			mc.getIntegratedServer().setDifficultyForAllWorlds(net.minecraft.world.EnumDifficulty.PEACEFUL);
			// noon and a clear sky behind the inventory
			net.minecraft.world.WorldServer overworld = mc.getIntegratedServer().worlds[0];
			overworld.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
			overworld.setWorldTime(6000);
			overworld.getWorldInfo().setRaining(false);
			overworld.getWorldInfo().setThundering(false);
			mc.player.rotationPitch = Float.parseFloat(System.getProperty("ponder.gif.pitch", "12"));
			mc.player.rotationYaw = Float.parseFloat(System.getProperty("ponder.gif.yaw", "0"));
			EntityPlayer player = mc.player;
			player.inventory.clear();
			String[] row = {"villagerbackport:barrel", "villagerbackport:lantern", "buzzybeesbackport:beehive",
				"trailsandtalesbackport:cherry_log", "netherupdatebackport:netherite_block",
				"updateaquaticbackport:blue_ice", "wildupdatebackport:mud"};
			player.inventory.setInventorySlotContents(9 + 4, campfire.copy());
			for (int i = 0; i < row.length; i++) {
				Item item = Item.REGISTRY.getObject(new ResourceLocation(row[i]));
				if (item != null)
					player.inventory.setInventorySlotContents(i < 4 ? 9 + i : 9 + i + 1, new ItemStack(item));
			}
			player.inventory.setInventorySlotContents(0, new ItemStack(Blocks.PISTON));
			player.inventory.setInventorySlotContents(1, new ItemStack(Blocks.LEVER));
			// the same items on the server's copy, so no inventory sync clears them
			EntityPlayer server = mc.getIntegratedServer().getPlayerList().getPlayerByUUID(player.getUniqueID());
			if (server != null)
				for (int i = 0; i < player.inventory.getSizeInventory(); i++)
					server.inventory.setInventorySlotContents(i, player.inventory.getStackInSlot(i).copy());
			mc.displayGuiScreen(new HoverInventory(player));
			return true;
		});
		waitTicks(10);
		steps.add(() -> {
			startRecording();
			marker = "inventory";
			return true;
		});
		waitTicks(35);
		// Hold [W]: the handler's own fill rule, driven here because the key cannot be pressed for us.
		steps.add(() -> {
			marker = "hold";
			LerpedFloat progress = holdProgress();
			float value = progress.getValue();
			// the handler takes .05 off every tick the key is up, so this runs .05 ahead and opens a tick early
			if (value >= .95f) {
				progress.startWithValue(0);
				ScreenOpener.transitionTo(PonderUI.of(campfire));
				marker = "showcase";
				return true;
			}
			progress.setValue(Math.min(1, value + Math.max(.25f, value) * .25f + .05f));
			return false;
		});
		waitTicks(20);
		steps.add(() -> mc.currentScreen instanceof PonderUI && ((PonderUI) mc.currentScreen).getActiveScene().isFinished());
		waitTicks(20);
		steps.add(() -> {
			marker = "groovy";
			ScreenOpener.transitionTo(PonderUI.of(new ItemStack(Blocks.REDSTONE_LAMP)));
			return true;
		});
		waitTicks(20);
		steps.add(() -> mc.currentScreen instanceof PonderUI && ((PonderUI) mc.currentScreen).getActiveScene().isFinished());
		waitTicks(20);
		steps.add(() -> {
			recording = false;
			csv.close();
			writers.shutdown();
			try {
				writers.awaitTermination(5, TimeUnit.MINUTES);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			Ponder.LOGGER.info("PONDER GIF FRAMES DONE {} frames", frame);
			PonderUI.closeAll();
			mc.shutdown();
			return true;
		});
	}

	private static LerpedFloat holdProgress() {
		try {
			Class<?> handler = Class.forName("com.exiledradio.ponder.client.PonderTooltipHandler");
			Field f = handler.getDeclaredField("holdKeyProgress");
			f.setAccessible(true);
			return (LerpedFloat) f.get(null);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}

	private void startRecording() {
		Minecraft mc = Minecraft.getMinecraft();
		dir = new File(mc.gameDir, "gifframes");
		try {
			FileUtils.deleteDirectory(dir);
			dir.mkdirs();
			csv = new PrintWriter(new FileWriter(new File(dir, "frames.csv")));
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		csv.println("frame,ms,marker,screen,scene_time");
		startMs = System.currentTimeMillis();
		lastFrameMs = startMs - FRAME_MS;
		recording = true;
	}

	@SubscribeEvent
	public void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		// no "New Recipes Unlocked!" over the inventory
		Minecraft.getMinecraft().getToastGui().clear();
		if (step < 0 || stepDone) {
			step++;
			stepDone = false;
		}
		if (step >= steps.size())
			return;
		try {
			stepDone = steps.get(step).getAsBoolean();
		} catch (RuntimeException e) {
			Ponder.LOGGER.error("PONDER GIF step {} threw", step, e);
			stepDone = true;
		}
	}

	/** No hearts or hotbar under the screens: 1.12 draws the HUD whenever a screen is open, hideGUI or not. */
	@SubscribeEvent
	public void onOverlay(net.minecraftforge.client.event.RenderGameOverlayEvent.Pre event) {
		if (event.getType() == net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType.ALL)
			event.setCanceled(true);
	}

	@SubscribeEvent
	public void onRender(TickEvent.RenderTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !recording)
			return;
		long now = System.currentTimeMillis();
		if (now - lastFrameMs < FRAME_MS)
			return;
		lastFrameMs = now;
		Minecraft mc = Minecraft.getMinecraft();
		BufferedImage image = ScreenShotHelper.createScreenshot(mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
		int n = frame++;
		String screen = mc.currentScreen == null ? "none" : mc.currentScreen.getClass().getSimpleName();
		int sceneTime = mc.currentScreen instanceof PonderUI ? ((PonderUI) mc.currentScreen).getActiveScene().getCurrentTime() : -1;
		csv.println(n + "," + (now - startMs) + "," + marker + "," + screen + "," + sceneTime);
		File out = new File(dir, String.format("%05d.png", n));
		writers.submit(() -> {
			try {
				ImageIO.write(image, "png", out);
			} catch (IOException e) {
				Ponder.LOGGER.warn("frame {}", n, e);
			}
		});
	}

	/** The player inventory with the mouse parked on the campfire, so its tooltip shows. */
	private static class HoverInventory extends GuiInventory {

		HoverInventory(EntityPlayer player) {
			super(player);
		}

		/** A lighter dim than vanilla's, so the world around the inventory stays bright in the GIF. */
		@Override
		public void drawDefaultBackground() {
			drawGradientRect(0, 0, width, height, 0x30101010, 0x40101010);
		}

		@Override
		public void drawScreen(int mouseX, int mouseY, float partialTicks) {
			// inventory slot 13: top row of the 3x9 grid, column 4, at 8 + 4 * 18, 84
			int x = guiLeft + 8 + 4 * 18 + 8;
			int y = guiTop + 84 + 8;
			super.drawScreen(x, y, partialTicks);
		}
	}
}
