package com.exiledradio.ponder.api;

import net.minecraft.world.World;

@FunctionalInterface
public interface ParticleEmitter {
	void create(World world, double x, double y, double z);
}
