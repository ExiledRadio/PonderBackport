package com.exiledradio.ponder.foundation.instruction;

import java.util.Random;

import com.exiledradio.ponder.api.ParticleEmitter;
import com.exiledradio.ponder.foundation.PonderScene;

import net.minecraft.util.math.Vec3d;

public class EmitParticlesInstruction extends TickingInstruction {

	private static final Random RANDOM = new Random();

	private final Vec3d anchor;
	private final ParticleEmitter emitter;
	private final float runsPerTick;

	public EmitParticlesInstruction(Vec3d anchor, ParticleEmitter emitter, float runsPerTick, int ticks) {
		super(false, ticks);
		this.anchor = anchor;
		this.emitter = emitter;
		this.runsPerTick = runsPerTick;
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		int runs = (int) runsPerTick;
		if (RANDOM.nextFloat() < (runsPerTick - runs))
			runs++;
		for (int i = 0; i < runs; i++)
			emitter.create(scene.getWorld(), anchor.x, anchor.y, anchor.z);
	}
}
