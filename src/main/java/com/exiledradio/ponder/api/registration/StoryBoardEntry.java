package com.exiledradio.ponder.api.registration;

import java.util.List;

import com.exiledradio.ponder.api.scene.PonderStoryBoard;

import net.minecraft.util.ResourceLocation;

public interface StoryBoardEntry {

	PonderStoryBoard getBoard();

	String getNamespace();

	ResourceLocation getSchematicLocation();

	/** The item registry name this scene belongs to. */
	ResourceLocation getComponent();

	List<ResourceLocation> getTags();

	List<SceneOrderingEntry> getOrderingEntries();

	/** Places this scene before another scene of the same namespace, if that scene exists. */
	default StoryBoardEntry orderBefore(String otherSceneId) {
		return orderBefore(getNamespace(), otherSceneId);
	}

	StoryBoardEntry orderBefore(String namespace, String otherSceneId);

	default StoryBoardEntry orderAfter(String otherSceneId) {
		return orderAfter(getNamespace(), otherSceneId);
	}

	StoryBoardEntry orderAfter(String namespace, String otherSceneId);

	/** Makes the tag flash while this scene plays. */
	StoryBoardEntry highlightTag(ResourceLocation tag);

	StoryBoardEntry highlightTags(ResourceLocation... tags);

	StoryBoardEntry highlightAllTags();

	/**
	 * 1.12 only: show this scene only for stacks with this metadata (wool colors, ore variants).
	 * Default: every metadata.
	 */
	StoryBoardEntry forMetadata(int metadata);

	/** -1 for every metadata. */
	int getMetadata();

	enum SceneOrderingType {
		BEFORE, AFTER
	}

	final class SceneOrderingEntry {
		private final SceneOrderingType type;
		private final ResourceLocation sceneId;

		public SceneOrderingEntry(SceneOrderingType type, ResourceLocation sceneId) {
			this.type = type;
			this.sceneId = sceneId;
		}

		public static SceneOrderingEntry after(String namespace, String sceneId) {
			return new SceneOrderingEntry(SceneOrderingType.AFTER, new ResourceLocation(namespace, sceneId));
		}

		public static SceneOrderingEntry before(String namespace, String sceneId) {
			return new SceneOrderingEntry(SceneOrderingType.BEFORE, new ResourceLocation(namespace, sceneId));
		}

		public SceneOrderingType type() {
			return type;
		}

		public ResourceLocation sceneId() {
			return sceneId;
		}
	}
}
