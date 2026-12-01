package com.exiledradio.ponder.foundation.registration;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;

import org.apache.commons.lang3.tuple.Pair;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.foundation.PonderIndex;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

/**
 * Scene, tag and shared text. Every entry has an English default given in code; the current
 * language file wins when it has the key, so mods and packs need no lang file for English.
 */
public class PonderLocalization {

	public static final String LANG_PREFIX = "ponder.";
	public static final String UI_PREFIX = "ui.";

	public final Map<ResourceLocation, String> shared = new HashMap<>();
	public final Map<ResourceLocation, Pair<String, String>> tag = new HashMap<>();
	public final Map<ResourceLocation, Map<String, String>> specific = new HashMap<>();

	private static final Map<String, String> GENERAL = new TreeMap<>();

	static {
		GENERAL.put("hold_to_ponder", "Hold [%1$s] to Ponder");
		GENERAL.put("subject", "Subject of this scene");
		GENERAL.put("pondering", "Pondering about...");
		GENERAL.put("pondering_tag", "Pondering about...");
		GENERAL.put("identify_mode", "Identify mode active.\nUnpause with [%1$s]");
		GENERAL.put("associated", "Associated Entries");
		GENERAL.put("close", "Close");
		GENERAL.put("identify", "Identify");
		GENERAL.put("next", "Next Scene");
		GENERAL.put("next_up", "Up Next:");
		GENERAL.put("previous", "Previous Scene");
		GENERAL.put("replay", "Replay");
		GENERAL.put("think_back", "Think Back");
		GENERAL.put("slow_text", "Comfy Reading");
		GENERAL.put("exit", "Exit");
		GENERAL.put("welcome", "Welcome to Ponder");
		GENERAL.put("categories", "Available Categories for %1$s");
		GENERAL.put("index_description", "Click one of the icons below to learn about its associated Items and Blocks");
		GENERAL.put("index_title", "Ponder Index");
		GENERAL.put("no_scenes", "No scenes were found for this item");
	}

	/** A Ponder UI string, {@code ponder.ui.<key>}. */
	public static String ui(String key, Object... params) {
		return translateOr(Ponder.MOD_ID + "." + UI_PREFIX + key, GENERAL.getOrDefault(key, key), params);
	}

	public static String translateOr(String langKey, String fallback, Object... params) {
		if (I18n.hasKey(langKey))
			return I18n.format(langKey, params);
		if (fallback == null)
			return langKey;
		try {
			return params.length == 0 ? fallback : String.format(fallback, params);
		} catch (Exception e) {
			return fallback;
		}
	}

	public void clearAll() {
		shared.clear();
		tag.clear();
		specific.clear();
	}

	public void clearShared() {
		shared.clear();
	}

	public void registerShared(ResourceLocation key, String enUS) {
		shared.put(key, enUS);
	}

	public void registerTag(ResourceLocation key, String title, String description) {
		tag.put(key, Pair.of(title, description));
	}

	public void registerSpecific(ResourceLocation sceneId, String key, String enUS) {
		specific.computeIfAbsent(sceneId, $ -> new HashMap<>()).put(key, enUS);
	}

	public static String langKeyForShared(ResourceLocation k) {
		return k.getNamespace() + "." + LANG_PREFIX + "shared." + k.getPath();
	}

	public static String langKeyForTag(ResourceLocation k) {
		return k.getNamespace() + "." + LANG_PREFIX + "tag." + k.getPath();
	}

	public static String langKeyForTagDescription(ResourceLocation k) {
		return k.getNamespace() + "." + LANG_PREFIX + "tag." + k.getPath() + ".description";
	}

	public static String langKeyForSpecific(ResourceLocation sceneId, String k) {
		return sceneId.getNamespace() + "." + LANG_PREFIX + sceneId.getPath() + "." + k;
	}

	/** In editing mode the code text always wins, so authors see their edits without a lang file. */
	private static boolean codeFirst() {
		return PonderIndex.editingModeActive();
	}

	private static String pick(String langKey, String fallback, Object... params) {
		if (codeFirst() && fallback != null) {
			try {
				return params.length == 0 ? fallback : String.format(fallback, params);
			} catch (Exception e) {
				return fallback;
			}
		}
		return translateOr(langKey, fallback, params);
	}

	public String getShared(ResourceLocation key) {
		return pick(langKeyForShared(key), shared.get(key));
	}

	public String getShared(ResourceLocation key, Object... params) {
		return pick(langKeyForShared(key), shared.get(key), params);
	}

	public String getTagName(ResourceLocation key) {
		Pair<String, String> t = tag.get(key);
		return pick(langKeyForTag(key), t == null ? null : t.getLeft());
	}

	public String getTagDescription(ResourceLocation key) {
		Pair<String, String> t = tag.get(key);
		return pick(langKeyForTagDescription(key), t == null ? null : t.getRight());
	}

	public String getSpecific(ResourceLocation sceneId, String k) {
		Map<String, String> map = specific.get(sceneId);
		return pick(langKeyForSpecific(sceneId, k), map == null ? null : map.get(k));
	}

	public String getSpecific(ResourceLocation sceneId, String k, Object... params) {
		Map<String, String> map = specific.get(sceneId);
		return pick(langKeyForSpecific(sceneId, k), map == null ? null : map.get(k), params);
	}

	/** Every English default of one namespace, as lang file lines, for {@code /ponder lang}. */
	public void provideLang(String namespace, BiConsumer<String, String> consumer) {
		if (namespace.equals(Ponder.MOD_ID)) {
			GENERAL.forEach((k, v) -> consumer.accept(Ponder.MOD_ID + "." + UI_PREFIX + k, v));
			consumer.accept("ponder.ponder.shared.sneak_and", "Sneak +");
			consumer.accept("ponder.ponder.shared.ctrl_and", "Ctrl +");
		}
		new TreeMap<>(shared).forEach((k, v) -> {
			if (k.getNamespace().equals(namespace))
				consumer.accept(langKeyForShared(k), v);
		});
		new TreeMap<>(tag).forEach((k, v) -> {
			if (k.getNamespace().equals(namespace)) {
				consumer.accept(langKeyForTag(k), v.getLeft());
				consumer.accept(langKeyForTagDescription(k), v.getRight());
			}
		});
		new TreeMap<>(specific).forEach((id, entries) -> {
			if (id.getNamespace().equals(namespace))
				new TreeMap<>(entries).forEach((k, v) -> consumer.accept(langKeyForSpecific(id, k), v));
		});
	}
}
