package com.exiledradio.ponder.foundation.registration;

import java.util.function.Consumer;

import com.exiledradio.ponder.api.registration.MultiSceneBuilder;
import com.exiledradio.ponder.api.registration.PonderSceneRegistrationHelper;
import com.exiledradio.ponder.api.registration.StoryBoardEntry;
import com.exiledradio.ponder.api.scene.PonderStoryBoard;

import net.minecraft.util.ResourceLocation;

public class GenericMultiSceneBuilder<T> implements MultiSceneBuilder {

	private final PonderSceneRegistrationHelper<T> helper;
	private final Iterable<? extends T> components;

	public GenericMultiSceneBuilder(PonderSceneRegistrationHelper<T> helper, Iterable<? extends T> components) {
		this.helper = helper;
		this.components = components;
	}

	@Override
	public MultiSceneBuilder addStoryBoard(ResourceLocation schematicLocation, PonderStoryBoard storyBoard) {
		return addStoryBoard(schematicLocation, storyBoard, $ -> {
		});
	}

	@Override
	public MultiSceneBuilder addStoryBoard(ResourceLocation schematicLocation, PonderStoryBoard storyBoard,
		ResourceLocation... tags) {
		return addStoryBoard(schematicLocation, storyBoard, sb -> sb.highlightTags(tags));
	}

	@Override
	public MultiSceneBuilder addStoryBoard(ResourceLocation schematicLocation, PonderStoryBoard storyBoard,
		Consumer<StoryBoardEntry> extras) {
		for (T c : components)
			extras.accept(helper.addStoryBoard(c, schematicLocation, storyBoard));
		return this;
	}

	@Override
	public MultiSceneBuilder addStoryBoard(String schematicPath, PonderStoryBoard storyBoard) {
		return addStoryBoard(helper.asLocation(schematicPath), storyBoard);
	}

	@Override
	public MultiSceneBuilder addStoryBoard(String schematicPath, PonderStoryBoard storyBoard,
		ResourceLocation... tags) {
		return addStoryBoard(helper.asLocation(schematicPath), storyBoard, tags);
	}

	@Override
	public MultiSceneBuilder addStoryBoard(String schematicPath, PonderStoryBoard storyBoard,
		Consumer<StoryBoardEntry> extras) {
		return addStoryBoard(helper.asLocation(schematicPath), storyBoard, extras);
	}
}
