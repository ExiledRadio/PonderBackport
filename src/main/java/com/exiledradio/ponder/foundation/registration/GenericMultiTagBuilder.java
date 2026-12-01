package com.exiledradio.ponder.foundation.registration;

import java.util.List;

import com.exiledradio.ponder.api.registration.MultiTagBuilder;
import com.exiledradio.ponder.api.registration.PonderTagRegistrationHelper;

import net.minecraft.util.ResourceLocation;

public final class GenericMultiTagBuilder {

	private GenericMultiTagBuilder() {
	}

	public static class TagImpl<T> implements MultiTagBuilder.Tag<T> {
		private final PonderTagRegistrationHelper<T> helper;
		private final List<ResourceLocation> tags;

		public TagImpl(PonderTagRegistrationHelper<T> helper, List<ResourceLocation> tags) {
			this.helper = helper;
			this.tags = tags;
		}

		@Override
		public MultiTagBuilder.Tag<T> add(T component) {
			tags.forEach(tag -> helper.addTagToComponent(component, tag));
			return this;
		}
	}

	public static class ComponentImpl<T> implements MultiTagBuilder.Component {
		private final PonderTagRegistrationHelper<T> helper;
		private final List<T> components;

		public ComponentImpl(PonderTagRegistrationHelper<T> helper, List<T> components) {
			this.helper = helper;
			this.components = components;
		}

		@Override
		public MultiTagBuilder.Component add(ResourceLocation tag) {
			components.forEach(component -> helper.addTagToComponent(component, tag));
			return this;
		}
	}
}
