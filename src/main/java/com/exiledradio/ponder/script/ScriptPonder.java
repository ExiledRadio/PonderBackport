package com.exiledradio.ponder.script;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.scene.PonderStoryBoard;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * What scripts declared: scenes, tags and removals. Engine bindings (GroovyScript, CraftTweaker)
 * fill it; on the client the {@code ScriptPlugin} turns it into Ponder registrations. Holds only
 * plain data and functions, so scripts can run on a dedicated server too.
 */
public final class ScriptPonder {

	static final List<SceneDecl> SCENES = new ArrayList<>();
	static final List<TagDecl> TAGS = new ArrayList<>();
	static final List<ResourceLocation[]> TAG_ADDITIONS = new ArrayList<>();
	static final Set<ResourceLocation> REMOVED = new LinkedHashSet<>();

	/** Default schematic: a 5x5 stone plate. */
	public static final ResourceLocation BASIC_STRUCTURE = new ResourceLocation(Ponder.MOD_ID, "basic");

	private ScriptPonder() {
	}

	/** Called before scripts run again (GroovyScript reload). */
	public static void clear() {
		SCENES.clear();
		TAGS.clear();
		TAG_ADDITIONS.clear();
		REMOVED.clear();
	}

	/** Called after scripts ran; on the client this re-registers every plugin. */
	public static void apply() {
		Ponder.proxy.reloadScenes();
	}

	public static Builder create(Object... items) {
		List<ItemStack> stacks = new ArrayList<>();
		for (Object o : flatten(items))
			stacks.add(ScriptValues.stack(o));
		if (stacks.isEmpty())
			throw new IllegalArgumentException("Ponder.create needs at least one item");
		return new Builder(stacks);
	}

	/** Removes every scene, from any mod, of these items. */
	public static void removeScenes(Object... items) {
		for (Object o : flatten(items))
			REMOVED.add(ScriptValues.stack(o).getItem().getRegistryName());
	}

	public static TagBuilder tag(Object id) {
		return new TagBuilder(ScriptValues.id(id));
	}

	/** PonderJS shape: createTag(id, iconItem, title, description, items...). */
	public static void createTag(Object id, Object icon, String title, String description, Object... items) {
		tag(id).icon(icon).title(title).description(description).items(items).register();
	}

	/** Adds items to an existing tag (any mod's). */
	public static void addToTag(Object tag, Object... items) {
		ResourceLocation t = ScriptValues.id(tag);
		for (Object o : flatten(items))
			TAG_ADDITIONS.add(new ResourceLocation[] {t, ScriptValues.stack(o).getItem().getRegistryName()});
	}

	static List<Object> flatten(Object[] items) {
		List<Object> out = new ArrayList<>();
		for (Object o : items) {
			if (o instanceof Object[])
				out.addAll(flatten((Object[]) o));
			else if (o instanceof Iterable)
				for (Object e : (Iterable<?>) o)
					out.add(e);
			else if (o != null)
				out.add(o);
		}
		return out;
	}

	public static final class Builder {
		private final List<ItemStack> items;
		private final List<ResourceLocation> tags = new ArrayList<>();

		Builder(List<ItemStack> items) {
			this.items = items;
		}

		/** Tags that flash during the following scenes. */
		public Builder tag(Object... tagIds) {
			for (Object o : flatten(tagIds))
				tags.add(ScriptValues.id(o));
			return this;
		}

		public Builder scene(String id, String title, ScriptStoryBoard storyBoard) {
			return scene(id, title, BASIC_STRUCTURE, storyBoard);
		}

		public Builder scene(String id, String title, Object schematic, ScriptStoryBoard storyBoard) {
			ResourceLocation sceneId = ScriptValues.id(id);
			ResourceLocation schematicId = ScriptValues.id(schematic);
			for (ItemStack stack : items)
				SCENES.add(new SceneDecl(stack, sceneId, title, schematicId, storyBoard, new ArrayList<>(tags)));
			return this;
		}
	}

	public static final class TagBuilder {
		final ResourceLocation id;
		String title = "";
		String description = "";
		ItemStack icon = ItemStack.EMPTY;
		boolean index = true;
		boolean iconInItems;
		final List<ItemStack> items = new ArrayList<>();

		TagBuilder(ResourceLocation id) {
			this.id = id;
		}

		public TagBuilder title(String title) {
			this.title = title;
			return this;
		}

		public TagBuilder description(String description) {
			this.description = description;
			return this;
		}

		public TagBuilder icon(Object item) {
			this.icon = ScriptValues.stack(item);
			return this;
		}

		public TagBuilder items(Object... items) {
			for (Object o : flatten(items))
				this.items.add(ScriptValues.stack(o));
			return this;
		}

		/** Keeps the tag out of the Ponder index. */
		public TagBuilder noIndex() {
			index = false;
			return this;
		}

		public TagBuilder addIconToItems() {
			iconInItems = true;
			return this;
		}

		public void register() {
			TAGS.add(new TagDecl(this));
		}
	}

	static final class SceneDecl {
		final ItemStack stack;
		final ResourceLocation id;
		final String title;
		final ResourceLocation schematic;
		final ScriptStoryBoard board;
		final List<ResourceLocation> tags;

		SceneDecl(ItemStack stack, ResourceLocation id, String title, ResourceLocation schematic, ScriptStoryBoard board,
			List<ResourceLocation> tags) {
			this.stack = stack;
			this.id = id;
			this.title = title;
			this.schematic = schematic;
			this.board = board;
			this.tags = tags;
		}

		PonderStoryBoard toStoryBoard() {
			return (scene, util) -> {
				scene.title(id.getPath(), title);
				try {
					board.program(new ScriptScene(scene, util), util);
				} catch (Throwable t) {
					Ponder.LOGGER.error("Ponder script scene {} failed", id, t);
					scene.overlay().showText(400).independent(40)
						.colored(com.exiledradio.ponder.api.PonderPalette.RED)
						.text("Script error in " + id + ": " + t);
				}
			};
		}
	}

	static final class TagDecl {
		final ResourceLocation id;
		final String title, description;
		final ItemStack icon;
		final boolean index;
		final List<ItemStack> items;

		TagDecl(TagBuilder b) {
			id = b.id;
			title = b.title;
			description = b.description;
			icon = b.icon;
			index = b.index;
			items = new ArrayList<>(b.items);
			if (b.iconInItems && !b.icon.isEmpty())
				items.add(b.icon);
		}
	}

	static List<ResourceLocation> tagList(List<ResourceLocation> tags) {
		return Arrays.asList(tags.toArray(new ResourceLocation[0]));
	}
}
