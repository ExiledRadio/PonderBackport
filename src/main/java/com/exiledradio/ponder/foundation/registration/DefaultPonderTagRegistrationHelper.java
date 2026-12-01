package com.exiledradio.ponder.foundation.registration;

import java.util.Arrays;
import java.util.Collections;
import java.util.function.Function;

import com.exiledradio.ponder.api.registration.MultiTagBuilder;
import com.exiledradio.ponder.api.registration.PonderTagRegistrationHelper;
import com.exiledradio.ponder.api.registration.TagBuilder;
import com.exiledradio.ponder.foundation.PonderTag;

import net.minecraft.util.ResourceLocation;

public class DefaultPonderTagRegistrationHelper implements PonderTagRegistrationHelper<ResourceLocation> {

	protected final String namespace;
	protected final PonderTagRegistry tagRegistry;
	protected final PonderLocalization localization;

	public DefaultPonderTagRegistrationHelper(String namespace, PonderTagRegistry tagRegistry,
		PonderLocalization localization) {
		this.namespace = namespace;
		this.tagRegistry = tagRegistry;
		this.localization = localization;
	}

	@Override
	public <S> PonderTagRegistrationHelper<S> withKeyFunction(Function<S, ResourceLocation> keyGen) {
		return new GenericPonderTagRegistrationHelper<>(this, keyGen);
	}

	@Override
	public TagBuilder registerTag(ResourceLocation location) {
		return new PonderTagBuilder(location, builder -> {
			PonderTag tag = new PonderTag(location, builder.textureIconLocation, builder.itemIcon, builder.mainItem);
			localization.registerTag(location, builder.title, builder.description);
			tagRegistry.registerTag(tag);
			if (builder.addToIndex)
				tagRegistry.listTag(tag);
		});
	}

	@Override
	public TagBuilder registerTag(String id) {
		return registerTag(id.contains(":") ? new ResourceLocation(id) : new ResourceLocation(namespace, id));
	}

	@Override
	public void addTagToComponent(ResourceLocation component, ResourceLocation tag) {
		tagRegistry.addTagToComponent(tag, component);
	}

	@Override
	public MultiTagBuilder.Tag<ResourceLocation> addToTag(ResourceLocation tag) {
		return new GenericMultiTagBuilder.TagImpl<>(this, Collections.singletonList(tag));
	}

	@Override
	public MultiTagBuilder.Tag<ResourceLocation> addToTag(ResourceLocation... tags) {
		return new GenericMultiTagBuilder.TagImpl<>(this, Arrays.asList(tags));
	}

	@Override
	public MultiTagBuilder.Component addToComponent(ResourceLocation component) {
		return new GenericMultiTagBuilder.ComponentImpl<>(this, Collections.singletonList(component));
	}

	@Override
	public MultiTagBuilder.Component addToComponent(ResourceLocation... components) {
		return new GenericMultiTagBuilder.ComponentImpl<>(this, Arrays.asList(components));
	}
}
