package com.exiledradio.ponder.foundation.registration;

import java.util.Arrays;
import java.util.Collections;
import java.util.function.Function;

import com.exiledradio.ponder.api.registration.MultiTagBuilder;
import com.exiledradio.ponder.api.registration.PonderTagRegistrationHelper;
import com.exiledradio.ponder.api.registration.TagBuilder;

import net.minecraft.util.ResourceLocation;

public class GenericPonderTagRegistrationHelper<T> implements PonderTagRegistrationHelper<T> {

	private final PonderTagRegistrationHelper<ResourceLocation> helperDelegate;
	private final Function<T, ResourceLocation> keyGen;

	public GenericPonderTagRegistrationHelper(PonderTagRegistrationHelper<ResourceLocation> helperDelegate,
		Function<T, ResourceLocation> keyGen) {
		this.helperDelegate = helperDelegate;
		this.keyGen = keyGen;
	}

	@Override
	public <S> PonderTagRegistrationHelper<S> withKeyFunction(Function<S, T> keyGen) {
		return new GenericPonderTagRegistrationHelper<>(helperDelegate, keyGen.andThen(this.keyGen));
	}

	@Override
	public TagBuilder registerTag(ResourceLocation location) {
		return helperDelegate.registerTag(location);
	}

	@Override
	public TagBuilder registerTag(String id) {
		return helperDelegate.registerTag(id);
	}

	@Override
	public void addTagToComponent(T component, ResourceLocation tag) {
		helperDelegate.addTagToComponent(keyGen.apply(component), tag);
	}

	@Override
	public MultiTagBuilder.Tag<T> addToTag(ResourceLocation tag) {
		return new GenericMultiTagBuilder.TagImpl<>(this, Collections.singletonList(tag));
	}

	@Override
	public MultiTagBuilder.Tag<T> addToTag(ResourceLocation... tags) {
		return new GenericMultiTagBuilder.TagImpl<>(this, Arrays.asList(tags));
	}

	@Override
	public MultiTagBuilder.Component addToComponent(T component) {
		return new GenericMultiTagBuilder.ComponentImpl<>(this, Collections.singletonList(component));
	}

	@SafeVarargs
	@Override
	public final MultiTagBuilder.Component addToComponent(T... components) {
		return new GenericMultiTagBuilder.ComponentImpl<>(this, Arrays.asList(components));
	}
}
