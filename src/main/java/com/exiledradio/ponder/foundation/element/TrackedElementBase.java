package com.exiledradio.ponder.foundation.element;

import java.lang.ref.WeakReference;
import java.util.function.Consumer;

import com.exiledradio.ponder.api.element.TrackedElement;
import com.exiledradio.ponder.api.level.PonderLevel;

import net.minecraft.util.BlockRenderLayer;

public abstract class TrackedElementBase<T> extends PonderElementBase implements TrackedElement<T> {

	private final WeakReference<T> reference;

	public TrackedElementBase(T wrapped) {
		this.reference = new WeakReference<>(wrapped);
	}

	@Override
	public void ifPresent(Consumer<T> func) {
		T resolved = reference.get();
		if (resolved == null)
			return;
		func.accept(resolved);
	}

	@Override
	public void renderFirst(PonderLevel world, float pt) {
	}

	@Override
	public void renderLayer(PonderLevel world, BlockRenderLayer layer, float pt) {
	}

	@Override
	public void renderLast(PonderLevel world, float pt) {
	}
}
