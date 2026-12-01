package com.exiledradio.ponder.foundation.element;

import java.util.function.Function;

import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.render.Outliner;

public class OutlinerElement extends AnimatedSceneElementBase {

	private final Function<Outliner, Outliner.OutlineParams> outlinerCall;
	private int overrideColor;

	public OutlinerElement(Function<Outliner, Outliner.OutlineParams> outlinerCall) {
		this.outlinerCall = outlinerCall;
		this.overrideColor = -1;
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		if (fade.getValue() < 1 / 16f)
			return;
		if (fade.getValue(0) > fade.getValue(1))
			return;
		Outliner.OutlineParams params = outlinerCall.apply(scene.getOutliner());
		if (overrideColor != -1)
			params.colored(overrideColor);
	}

	public void setColor(int overrideColor) {
		this.overrideColor = overrideColor;
	}
}
