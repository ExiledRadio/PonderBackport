package com.exiledradio.ponder.api.scene;

import java.util.function.Consumer;

import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.instruction.PonderInstruction;

public interface DebugInstructions {

	/** Shows the whole schematic at once. */
	void debugSchematic();

	void addInstructionInstance(PonderInstruction instruction);

	void enqueueCallback(Consumer<PonderScene> callback);
}
