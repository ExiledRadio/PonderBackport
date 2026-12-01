package com.exiledradio.ponder.foundation.instruction;

import com.exiledradio.ponder.api.PonderPalette;
import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.foundation.PonderScene;

public class OutlineSelectionInstruction extends TickingInstruction {

	private final PonderPalette color;
	private final Object slot;
	private final Selection selection;

	public OutlineSelectionInstruction(PonderPalette color, Object slot, Selection selection, int ticks) {
		super(false, ticks);
		this.color = color;
		this.slot = slot;
		this.selection = selection;
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		scene.getOutliner().showSelection(slot, selection).lineWidth(1 / 16f).colored(color.getColor());
	}
}
