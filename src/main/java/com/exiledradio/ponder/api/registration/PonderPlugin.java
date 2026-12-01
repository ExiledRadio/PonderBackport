package com.exiledradio.ponder.api.registration;

import com.exiledradio.ponder.api.level.PonderLevel;

import net.minecraft.util.ResourceLocation;

/**
 * A mod's (or a script's) source of scenes and tags. Add one with
 * {@code PonderIndex.addPlugin(plugin)} on the client, any time before post-init ends.
 */
public interface PonderPlugin {

	/** The id of the mod that added this plugin, and the default namespace of its scenes. */
	String getModId();

	default void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
	}

	default void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
	}

	default void registerSharedText(SharedTextRegistrationHelper helper) {
	}

	/** Called after a scene world is reset to its schematic. */
	default void onPonderLevelRestore(PonderLevel ponderLevel) {
	}

	default void indexExclusions(IndexExclusionHelper helper) {
	}
}
