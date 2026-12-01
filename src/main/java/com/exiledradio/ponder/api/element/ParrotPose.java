package com.exiledradio.ponder.api.element;

import java.util.Random;

import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.ui.PonderUI;
import com.exiledradio.ponder.util.AngleHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.input.Mouse;

public abstract class ParrotPose {

	// red, blue (hard to see on the dark background, skipped), green, cyan, gray
	private static final int[] VARIANTS = {0, 2, 3, 4};
	private static final Random RANDOM = new Random();

	public abstract void tick(PonderScene scene, EntityParrot entity, Vec3d location);

	public EntityParrot create(PonderLevel world) {
		EntityParrot entity = new EntityParrot(world);
		entity.setVariant(VARIANTS[RANDOM.nextInt(VARIANTS.length)]);
		return entity;
	}

	public static class DancePose extends ParrotPose {
		@Override
		public EntityParrot create(PonderLevel world) {
			EntityParrot entity = super.create(world);
			entity.setPartying(BlockPos.ORIGIN, true);
			return entity;
		}

		@Override
		public void tick(PonderScene scene, EntityParrot entity, Vec3d location) {
			entity.prevRotationYaw = entity.rotationYaw;
			entity.rotationYaw -= 2;
		}
	}

	public static class FlappyPose extends ParrotPose {
		@Override
		public void tick(PonderScene scene, EntityParrot entity, Vec3d location) {
			double length = new Vec3d(entity.posX, entity.posY, entity.posZ)
				.subtract(entity.lastTickPosX, entity.lastTickPosY, entity.lastTickPosZ)
				.length();
			entity.onGround = false;
			double phase = Math.min(length * 15, 8);
			float f = (float) ((PonderUI.ponderTicks % 100) * phase);
			entity.flapSpeed = MathHelper.sin(f) + 1;
			if (length == 0)
				entity.flapSpeed = 0;
		}
	}

	public abstract static class FaceVecPose extends ParrotPose {
		@Override
		public void tick(PonderScene scene, EntityParrot entity, Vec3d location) {
			Vec3d target = getFacedVec(scene);
			Vec3d eye = location.add(0, entity.getEyeHeight(), 0);
			double d0 = target.x - eye.x;
			double d1 = target.y - eye.y;
			double d2 = target.z - eye.z;
			double d3 = MathHelper.sqrt(d0 * d0 + d2 * d2);
			float targetPitch = MathHelper.wrapDegrees((float) -(MathHelper.atan2(d1, d3) * (180F / Math.PI)));
			float targetYaw = MathHelper.wrapDegrees((float) -(MathHelper.atan2(d2, d0) * (180F / Math.PI)) + 90);
			entity.rotationPitch = entity.rotationPitch + AngleHelper.getShortestAngleDiff(entity.rotationPitch, targetPitch) * .4f;
			entity.rotationYaw = entity.rotationYaw + AngleHelper.getShortestAngleDiff(entity.rotationYaw, targetYaw) * .4f;
			entity.rotationYawHead = entity.rotationYaw;
			entity.renderYawOffset = entity.rotationYaw;
		}

		protected abstract Vec3d getFacedVec(PonderScene scene);
	}

	public static class FacePointOfInterestPose extends FaceVecPose {
		@Override
		protected Vec3d getFacedVec(PonderScene scene) {
			return scene.getPointOfInterest();
		}
	}

	public static class FaceCursorPose extends FaceVecPose {
		@Override
		protected Vec3d getFacedVec(PonderScene scene) {
			Minecraft mc = Minecraft.getMinecraft();
			ScaledResolution res = new ScaledResolution(mc);
			double mouseX = Mouse.getX() * res.getScaledWidth_double() / mc.displayWidth;
			double mouseY = res.getScaledHeight_double() - Mouse.getY() * res.getScaledHeight_double() / mc.displayHeight;
			return scene.getTransform().screenToScene(mouseX, mouseY, 300, 0);
		}
	}
}
