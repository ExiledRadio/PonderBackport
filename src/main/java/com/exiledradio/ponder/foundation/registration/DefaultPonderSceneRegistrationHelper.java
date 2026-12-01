package com.exiledradio.ponder.foundation.registration;

import java.util.Arrays;
import java.util.function.Function;

import com.exiledradio.ponder.api.registration.MultiSceneBuilder;
import com.exiledradio.ponder.api.registration.PonderSceneRegistrationHelper;
import com.exiledradio.ponder.api.registration.StoryBoardEntry;
import com.exiledradio.ponder.api.scene.PonderStoryBoard;
import com.exiledradio.ponder.foundation.PonderStoryBoardEntry;

import net.minecraft.util.ResourceLocation;

public class DefaultPonderSceneRegistrationHelper implements PonderSceneRegistrationHelper<ResourceLocation> {

	protected final String namespace;
	protected final PonderSceneRegistry sceneRegistry;

	public DefaultPonderSceneRegistrationHelper(String namespace, PonderSceneRegistry sceneRegistry) {
		this.namespace = namespace;
		this.sceneRegistry = sceneRegistry;
	}

	@Override
	public <S> PonderSceneRegistrationHelper<S> withKeyFunction(Function<S, ResourceLocation> keyGen) {
		return new GenericPonderSceneRegistrationHelper<>(this, keyGen);
	}

	@Override
	public StoryBoardEntry addStoryBoard(ResourceLocation component, ResourceLocation schematicLocation,
		PonderStoryBoard storyBoard, ResourceLocation... tags) {
		PonderStoryBoardEntry entry = new PonderStoryBoardEntry(storyBoard, namespace, schematicLocation, component);
		entry.highlightTags(tags);
		sceneRegistry.addStoryBoard(entry);
		return entry;
	}

	@Override
	public StoryBoardEntry addStoryBoard(ResourceLocation component, String schematicPath,
		PonderStoryBoard storyBoard, ResourceLocation... tags) {
		return addStoryBoard(component, asLocation(schematicPath), storyBoard, tags);
	}

	@Override
	public MultiSceneBuilder forComponents(ResourceLocation... components) {
		return new GenericMultiSceneBuilder<>(this, Arrays.asList(components));
	}

	@Override
	public MultiSceneBuilder forComponents(Iterable<? extends ResourceLocation> components) {
		return new GenericMultiSceneBuilder<>(this, components);
	}

	@Override
	public ResourceLocation asLocation(String path) {
		return path.contains(":") ? new ResourceLocation(path) : new ResourceLocation(namespace, path);
	}
}
