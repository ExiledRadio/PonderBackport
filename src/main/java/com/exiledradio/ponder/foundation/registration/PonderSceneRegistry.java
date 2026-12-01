package com.exiledradio.ponder.foundation.registration;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.api.registration.StoryBoardEntry;
import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.PonderStoryBoardEntry;
import com.exiledradio.ponder.foundation.content.DebugScenes;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class PonderSceneRegistry {

	private final PonderLocalization localization;
	private final Multimap<ResourceLocation, StoryBoardEntry> scenes;

	public PonderSceneRegistry(PonderLocalization localization) {
		this.localization = localization;
		scenes = LinkedHashMultimap.create();
	}

	public void clearRegistry() {
		scenes.clear();
	}

	public void addStoryBoard(StoryBoardEntry entry) {
		scenes.put(entry.getComponent(), entry);
	}

	/** Removes every scene for a component, for scripts that replace a mod's scenes. */
	public void removeAll(ResourceLocation component) {
		scenes.removeAll(component);
	}

	public Collection<Map.Entry<ResourceLocation, StoryBoardEntry>> getRegisteredEntries() {
		return scenes.entries();
	}

	public boolean doScenesExistForId(ResourceLocation id) {
		return scenes.containsKey(id);
	}

	public boolean doScenesExistFor(ItemStack stack) {
		if (stack.isEmpty() || stack.getItem().getRegistryName() == null)
			return false;
		for (StoryBoardEntry e : scenes.get(stack.getItem().getRegistryName()))
			if (matches(e, stack))
				return true;
		return false;
	}

	private static boolean matches(StoryBoardEntry entry, ItemStack stack) {
		return entry.getMetadata() < 0 || stack.isEmpty() || entry.getMetadata() == stack.getMetadata();
	}

	/** One stack per component (and per metadata for meta-specific scenes), for the index. */
	public List<ItemStack> getIndexedItems() {
		Set<String> seen = new LinkedHashSet<>();
		List<ItemStack> result = new ArrayList<>();
		for (Map.Entry<ResourceLocation, StoryBoardEntry> e : scenes.entries()) {
			Item item = Item.REGISTRY.getObject(e.getKey());
			if (item == null || PonderIndex.isExcludedFromIndex(item))
				continue;
			int meta = Math.max(0, e.getValue().getMetadata());
			if (seen.add(e.getKey() + "@" + meta))
				result.add(new ItemStack(item, 1, meta));
		}
		return result;
	}

	public List<PonderScene> compile(ResourceLocation id) {
		return compile(id, ItemStack.EMPTY);
	}

	public List<PonderScene> compile(ItemStack stack) {
		if (stack.isEmpty() || stack.getItem().getRegistryName() == null)
			return Collections.emptyList();
		return compile(stack.getItem().getRegistryName(), stack);
	}

	public List<PonderScene> compile(ResourceLocation id, ItemStack stack) {
		if (PonderIndex.editingModeActive())
			PonderIndex.reload();
		List<StoryBoardEntry> entries = new ArrayList<>();
		for (StoryBoardEntry e : scenes.get(id))
			if (matches(e, stack))
				entries.add(e);
		if (entries.isEmpty())
			return Collections.emptyList();
		return compile(entries);
	}

	public List<PonderScene> compileEmpty() {
		return compile(Collections.singletonList(new PonderStoryBoardEntry(DebugScenes::empty, Ponder.MOD_ID,
			"debug/scene_1", new ResourceLocation("minecraft", "stick"))));
	}

	public List<PonderScene> compile(Collection<StoryBoardEntry> entries) {
		if (PonderIndex.editingModeActive()) {
			localization.clearShared();
			PonderIndex.gatherSharedText();
		}
		List<PonderScene> result = new ArrayList<>();
		for (StoryBoardEntry storyBoard : entries) {
			try {
				PonderLevel level = new PonderLevel();
				SchematicLoader.place(storyBoard.getSchematicLocation(), level);
				level.createBackup();
				PonderScene scene = compileScene(localization, storyBoard, level);
				scene.begin();
				result.add(scene);
			} catch (Exception e) {
				Ponder.LOGGER.error("Ponder scene {} for {} failed to compile", storyBoard.getSchematicLocation(),
					storyBoard.getComponent(), e);
			}
		}
		return result;
	}

	public static PonderScene compileScene(PonderLocalization localization, StoryBoardEntry sb, PonderLevel level) {
		PonderScene scene = new PonderScene(level, localization, sb.getNamespace(), sb.getComponent(), sb.getTags(),
			sb.getOrderingEntries());
		SceneBuilder builder = scene.builder();
		sb.getBoard().program(builder, scene.getSceneBuildingUtil());
		return scene;
	}

	/** Runs every storyboard without a world, only to collect its English text. */
	public void collectText() {
		for (StoryBoardEntry sb : new ArrayList<>(scenes.values())) {
			try {
				PonderScene scene = new PonderScene(null, localization, sb.getNamespace(), sb.getComponent(),
					sb.getTags(), sb.getOrderingEntries());
				sb.getBoard().program(scene.builder(), scene.getSceneBuildingUtil());
			} catch (Exception e) {
				Ponder.LOGGER.debug("Collecting text of {} failed", sb.getSchematicLocation(), e);
			}
		}
	}
}
