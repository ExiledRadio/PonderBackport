package com.exiledradio.ponder.foundation;

import com.exiledradio.ponder.api.scene.PositionUtil;
import com.exiledradio.ponder.api.scene.SceneBuildingUtil;
import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.api.scene.SelectionUtil;
import com.exiledradio.ponder.api.scene.VectorUtil;
import com.exiledradio.ponder.util.VecHelper;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public class PonderSceneBuildingUtil implements SceneBuildingUtil {

	private final SelectionUtil select;
	private final VectorUtil vector;
	private final PositionUtil grid;
	private final StructureBoundingBox sceneBounds;

	public PonderSceneBuildingUtil(StructureBoundingBox sceneBounds) {
		this.sceneBounds = sceneBounds;
		this.select = new PonderSelectionUtil();
		this.vector = new PonderVectorUtil();
		this.grid = new PonderPositionUtil();
	}

	@Override
	public SelectionUtil select() {
		return select;
	}

	@Override
	public VectorUtil vector() {
		return vector;
	}

	@Override
	public PositionUtil grid() {
		return grid;
	}

	public class PonderPositionUtil implements PositionUtil {
		@Override
		public BlockPos at(int x, int y, int z) {
			return new BlockPos(x, y, z);
		}

		@Override
		public BlockPos zero() {
			return at(0, 0, 0);
		}
	}

	public class PonderVectorUtil implements VectorUtil {
		@Override
		public Vec3d centerOf(int x, int y, int z) {
			return centerOf(grid.at(x, y, z));
		}

		@Override
		public Vec3d centerOf(BlockPos pos) {
			return VecHelper.getCenterOf(pos);
		}

		@Override
		public Vec3d topOf(int x, int y, int z) {
			return blockSurface(grid.at(x, y, z), EnumFacing.UP);
		}

		@Override
		public Vec3d topOf(BlockPos pos) {
			return blockSurface(pos, EnumFacing.UP);
		}

		@Override
		public Vec3d blockSurface(BlockPos pos, EnumFacing face) {
			return blockSurface(pos, face, 0);
		}

		@Override
		public Vec3d blockSurface(BlockPos pos, EnumFacing face, float margin) {
			return centerOf(pos).add(VecHelper.of(face).scale(.5f + margin));
		}

		@Override
		public Vec3d of(double x, double y, double z) {
			return new Vec3d(x, y, z);
		}
	}

	public class PonderSelectionUtil implements SelectionUtil {
		@Override
		public Selection everywhere() {
			return SelectionImpl.of(sceneBounds);
		}

		@Override
		public Selection position(int x, int y, int z) {
			return position(grid.at(x, y, z));
		}

		@Override
		public Selection position(BlockPos pos) {
			return cuboid(pos, BlockPos.ORIGIN);
		}

		@Override
		public Selection fromTo(int x, int y, int z, int x2, int y2, int z2) {
			return fromTo(new BlockPos(x, y, z), new BlockPos(x2, y2, z2));
		}

		@Override
		public Selection fromTo(BlockPos pos1, BlockPos pos2) {
			return cuboid(pos1, pos2.subtract(pos1));
		}

		@Override
		public Selection column(int x, int z) {
			return cuboid(new BlockPos(x, 1, z), new Vec3i(0, sceneBounds.getYSize(), 0));
		}

		@Override
		public Selection layer(int y) {
			return layers(y, 1);
		}

		@Override
		public Selection layersFrom(int y) {
			return layers(y, sceneBounds.getYSize() - y);
		}

		@Override
		public Selection layers(int y, int height) {
			return cuboid(new BlockPos(0, y, 0),
				new Vec3i(sceneBounds.getXSize() - 1, Math.min(sceneBounds.getYSize() - y, height) - 1,
					sceneBounds.getZSize() - 1));
		}

		@Override
		public Selection cuboid(BlockPos origin, Vec3i size) {
			return SelectionImpl.of(new StructureBoundingBox(origin, origin.add(size)));
		}
	}
}
