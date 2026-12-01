package com.exiledradio.ponder.api.registration;

import java.util.function.Function;

import com.exiledradio.ponder.api.scene.PonderStoryBoard;

import net.minecraft.util.ResourceLocation;

/**
 * Registers scenes for components. The base helper keys components by item registry name; use
 * {@link #withKeyFunction} to register with your own types, for example
 * {@code helper.withKeyFunction(Item::getRegistryName)}.
 */
public interface PonderSceneRegistrationHelper<T> {

	<S> PonderSceneRegistrationHelper<S> withKeyFunction(Function<S, T> keyGen);

	StoryBoardEntry addStoryBoard(T component, ResourceLocation schematicLocation, PonderStoryBoard storyBoard,
		ResourceLocation... tags);

	/** {@code schematicPath} is in the plugin's namespace: {@code assets/<modid>/ponder/<path>.nbt}. */
	StoryBoardEntry addStoryBoard(T component, String schematicPath, PonderStoryBoard storyBoard,
		ResourceLocation... tags);

	@SuppressWarnings("unchecked")
	MultiSceneBuilder forComponents(T... components);

	MultiSceneBuilder forComponents(Iterable<? extends T> components);

	ResourceLocation asLocation(String path);
}
