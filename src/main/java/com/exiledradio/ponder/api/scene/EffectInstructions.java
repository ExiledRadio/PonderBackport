package com.exiledradio.ponder.api.scene;

import com.exiledradio.ponder.api.ParticleEmitter;

import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public interface EffectInstructions {

	void emitParticles(Vec3d location, ParticleEmitter emitter, float amountPerCycle, int cycles);

	ParticleEmitter simpleParticleEmitter(EnumParticleTypes type, Vec3d motion, int... parameters);

	/** Like simpleParticleEmitter, but each particle starts at a random point in the block. */
	ParticleEmitter particleEmitterWithinBlockSpace(EnumParticleTypes type, Vec3d motion, int... parameters);

	void indicateRedstone(BlockPos pos);

	void indicateSuccess(BlockPos pos);

	void createRedstoneParticles(BlockPos pos, int color, int amount);
}
