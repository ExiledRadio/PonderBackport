package com.exiledradio.ponder.foundation.instruction;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.exiledradio.ponder.api.element.WorldSectionElement;
import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.element.WorldSectionElementImpl;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

public class DisplayWorldSectionInstruction extends FadeIntoSceneInstruction<WorldSectionElement> {

	private final Selection initialSelection;
	@Nullable
	private final Supplier<WorldSectionElement> mergeOnto;
	@Nullable
	private final BlockPos glue;

	public DisplayWorldSectionInstruction(int fadeInTicks, EnumFacing fadeInFrom, Selection selection,
		@Nullable Supplier<WorldSectionElement> mergeOnto) {
		this(fadeInTicks, fadeInFrom, selection, mergeOnto, null);
	}

	public DisplayWorldSectionInstruction(int fadeInTicks, EnumFacing fadeInFrom, Selection selection,
		@Nullable Supplier<WorldSectionElement> mergeOnto, @Nullable BlockPos glue) {
		super(fadeInTicks, fadeInFrom, new WorldSectionElementImpl(selection));
		initialSelection = selection;
		this.mergeOnto = mergeOnto;
		this.glue = glue;
	}

	@Override
	protected void firstTick(PonderScene scene) {
		super.firstTick(scene);
		if (mergeOnto != null) {
			WorldSectionElement target = mergeOnto.get();
			if (target != null)
				element.setAnimatedOffset(target.getAnimatedOffset(), true);
		}
		element.set(initialSelection);
		element.setVisible(true);
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		if (remainingTicks > 0)
			return;
		if (mergeOnto != null) {
			WorldSectionElement target = mergeOnto.get();
			if (target != null)
				element.mergeOnto(target);
		}
	}

	@Override
	protected Class<WorldSectionElement> getElementClass() {
		return WorldSectionElement.class;
	}
}
