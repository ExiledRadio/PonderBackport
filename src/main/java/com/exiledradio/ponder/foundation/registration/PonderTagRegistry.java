package com.exiledradio.ponder.foundation.registration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.foundation.PonderTag;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class PonderTagRegistry {

	private final Multimap<ResourceLocation, ResourceLocation> componentTagMap = LinkedHashMultimap.create();
	private final Map<ResourceLocation, PonderTag> registeredTags = new HashMap<>();
	private final List<PonderTag> listedTags = new ArrayList<>();

	private final PonderTag missing = new PonderTag(new ResourceLocation(Ponder.MOD_ID, "not_registered"), null,
		new ItemStack(Blocks.BARRIER), new ItemStack(Blocks.BARRIER));

	public void clearRegistry() {
		componentTagMap.clear();
		listedTags.clear();
		registeredTags.clear();
	}

	public void registerTag(PonderTag tag) {
		registeredTags.put(tag.getId(), tag);
	}

	public void listTag(PonderTag tag) {
		if (!listedTags.contains(tag))
			listedTags.add(tag);
	}

	public void addTagToComponent(ResourceLocation tag, ResourceLocation item) {
		componentTagMap.put(item, tag);
	}

	public PonderTag getRegisteredTag(ResourceLocation tagLocation) {
		PonderTag tag = registeredTags.get(tagLocation);
		if (tag != null)
			return tag;
		if (PonderTag.Highlight.ALL.equals(tagLocation))
			return new PonderTag(PonderTag.Highlight.ALL, null, ItemStack.EMPTY, ItemStack.EMPTY);
		return missing;
	}

	public List<PonderTag> getListedTags() {
		return listedTags;
	}

	public Set<PonderTag> getTags(ResourceLocation item) {
		Set<PonderTag> result = new LinkedHashSet<>();
		for (ResourceLocation id : componentTagMap.get(item))
			result.add(getRegisteredTag(id));
		return Collections.unmodifiableSet(result);
	}

	public Set<ResourceLocation> getItems(ResourceLocation tag) {
		Set<ResourceLocation> result = new LinkedHashSet<>();
		for (Map.Entry<ResourceLocation, ResourceLocation> e : componentTagMap.entries())
			if (e.getValue().equals(tag))
				result.add(e.getKey());
		return result;
	}

	public Set<ResourceLocation> getItems(PonderTag tag) {
		return getItems(tag.getId());
	}
}
