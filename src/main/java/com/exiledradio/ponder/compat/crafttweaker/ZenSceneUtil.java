package com.exiledradio.ponder.compat.crafttweaker;

import com.exiledradio.ponder.api.scene.SceneBuildingUtil;
import com.exiledradio.ponder.script.ScriptValues;

import crafttweaker.annotations.ZenRegister;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

/** Positions come back as [x, y, z] arrays, ready to pass to the other methods. */
@ZenRegister
@ZenClass("mods.ponder.SceneUtil")
public class ZenSceneUtil {

	private final SceneBuildingUtil util;

	ZenSceneUtil(SceneBuildingUtil util) {
		this.util = util;
	}

	private static double[] arr(Vec3d v) {
		return new double[] {v.x, v.y, v.z};
	}

	@ZenMethod
	public double[] topOf(int x, int y, int z) {
		return arr(util.vector().topOf(x, y, z));
	}

	@ZenMethod
	public double[] centerOf(int x, int y, int z) {
		return arr(util.vector().centerOf(x, y, z));
	}

	@ZenMethod
	public double[] blockSurface(int x, int y, int z, String face) {
		return arr(util.vector().blockSurface(new BlockPos(x, y, z), ScriptValues.facing(face)));
	}

	@ZenMethod
	public double[] vec(double x, double y, double z) {
		return new double[] {x, y, z};
	}

	@ZenMethod
	public int[] at(int x, int y, int z) {
		return new int[] {x, y, z};
	}

	@ZenMethod
	public int[] fromTo(int x, int y, int z, int x2, int y2, int z2) {
		return new int[] {x, y, z, x2, y2, z2};
	}
}
