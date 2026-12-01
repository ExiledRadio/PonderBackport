package com.exiledradio.ponder.foundation.element;

import com.exiledradio.ponder.api.element.EntityElement;

import net.minecraft.entity.Entity;

public class EntityElementImpl extends TrackedElementBase<Entity> implements EntityElement {

	public EntityElementImpl(Entity wrapped) {
		super(wrapped);
	}

	@Override
	public boolean isStillValid(Entity element) {
		return element.isEntityAlive();
	}
}
