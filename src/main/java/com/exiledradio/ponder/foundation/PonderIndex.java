package com.exiledradio.ponder.foundation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.PonderConfig;
import com.exiledradio.ponder.api.registration.PonderPlugin;
import com.exiledradio.ponder.foundation.registration.DefaultPonderSceneRegistrationHelper;
import com.exiledradio.ponder.foundation.registration.DefaultPonderTagRegistrationHelper;
import com.exiledradio.ponder.foundation.registration.PonderIndexExclusionHelper;
import com.exiledradio.ponder.foundation.registration.PonderLocalization;
import com.exiledradio.ponder.foundation.registration.PonderSceneRegistry;
import com.exiledradio.ponder.foundation.registration.PonderTagRegistry;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

/** The registry of plugins, scenes, tags and text. Add your plugin with {@link #addPlugin}. */
public final class PonderIndex {

	private static final PonderLocalization LOCALIZATION = new PonderLocalization();
	private static final PonderSceneRegistry SCENES = new PonderSceneRegistry(LOCALIZATION);
	private static final PonderTagRegistry TAGS = new PonderTagRegistry();
	private static final List<PonderPlugin> plugins = new ArrayList<>();
	private static final List<Predicate<Item>> indexExclusions = new ArrayList<>();
	/** By mod id, with scripts ({@link Ponder#PACK_NAMESPACE}) last so they can remove and replace scenes. */
	private static final Comparator<PonderPlugin> pluginComparator = Comparator
		.comparing((PonderPlugin p) -> p.getModId().equals(Ponder.PACK_NAMESPACE))
		.thenComparing(PonderPlugin::getModId);
	private static boolean registered;

	private PonderIndex() {
	}

	/** Adds a plugin. Safe at any time on the client; registers immediately if Ponder already has. */
	public static void addPlugin(PonderPlugin plugin) {
		synchronized (plugins) {
			plugins.add(plugin);
			plugins.sort(pluginComparator);
		}
		if (registered)
			reload();
	}

	public static void forEachPlugin(Consumer<PonderPlugin> action) {
		synchronized (plugins) {
			new ArrayList<>(plugins).forEach(action);
		}
	}

	public static void reload() {
		long start = System.nanoTime();
		LOCALIZATION.clearAll();
		SCENES.clearRegistry();
		TAGS.clearRegistry();
		indexExclusions.clear();
		registerAll();
		gatherSharedText();
		Ponder.LOGGER.info("Reloading Ponder plugins took {} ms", (System.nanoTime() - start) / 1_000_000);
	}

	public static void registerAll() {
		forEachPlugin(plugin -> {
			try {
				plugin.registerScenes(new DefaultPonderSceneRegistrationHelper(plugin.getModId(), SCENES));
			} catch (Exception e) {
				Ponder.LOGGER.error("Ponder plugin {} failed to register scenes", plugin.getModId(), e);
			}
		});
		forEachPlugin(plugin -> {
			try {
				plugin.registerTags(new DefaultPonderTagRegistrationHelper(plugin.getModId(), TAGS, LOCALIZATION));
			} catch (Exception e) {
				Ponder.LOGGER.error("Ponder plugin {} failed to register tags", plugin.getModId(), e);
			}
		});
		forEachPlugin(plugin -> {
			PonderIndexExclusionHelper helper = new PonderIndexExclusionHelper();
			plugin.indexExclusions(helper);
			indexExclusions.addAll(helper.getExclusions());
		});
		SCENES.collectText();
		registered = true;
	}

	public static void gatherSharedText() {
		LOCALIZATION.registerShared(new ResourceLocation(Ponder.MOD_ID, "sneak_and"), "Sneak +");
		LOCALIZATION.registerShared(new ResourceLocation(Ponder.MOD_ID, "ctrl_and"), "Ctrl +");
		forEachPlugin(plugin -> plugin.registerSharedText((key, enUS) -> LOCALIZATION.registerShared(
			new ResourceLocation(plugin.getModId(), key), enUS)));
	}

	public static boolean isExcludedFromIndex(Item item) {
		for (Predicate<Item> p : indexExclusions)
			if (p.test(item))
				return true;
		return false;
	}

	public static PonderSceneRegistry getSceneAccess() {
		return SCENES;
	}

	public static PonderTagRegistry getTagAccess() {
		return TAGS;
	}

	public static PonderLocalization getLangAccess() {
		return LOCALIZATION;
	}

	public static boolean editingModeActive() {
		return PonderConfig.editingMode;
	}

	public static boolean isRegistered() {
		return registered;
	}
}
