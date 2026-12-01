package com.exiledradio.ponder.foundation.element;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.exiledradio.ponder.api.element.ParrotElement;
import com.exiledradio.ponder.api.element.ParrotPose;
import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.render.SceneRenderHelper;
import com.exiledradio.ponder.util.AngleHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.util.math.Vec3d;

public class ParrotElementImpl extends AnimatedSceneElementBase implements ParrotElement {

	protected Vec3d location;
	@Nullable
	protected EntityParrot entity;
	protected ParrotPose pose;
	protected Supplier<? extends ParrotPose> initialPose;

	public static ParrotElement create(Vec3d location, Supplier<? extends ParrotPose> pose) {
		return new ParrotElementImpl(location, pose);
	}

	protected ParrotElementImpl(Vec3d location, Supplier<? extends ParrotPose> pose) {
		this.location = location;
		initialPose = pose;
		this.pose = initialPose.get();
	}

	@Override
	public void reset(PonderScene scene) {
		super.reset(scene);
		setPose(initialPose.get());
		if (entity == null)
			return;
		entity.setPosition(0, 0, 0);
		entity.prevPosX = entity.prevPosY = entity.prevPosZ = 0;
		entity.lastTickPosX = entity.lastTickPosY = entity.lastTickPosZ = 0;
		entity.rotationPitch = entity.prevRotationPitch = 0;
		entity.rotationYaw = entity.prevRotationYaw = 180;
	}

	private void ensureEntity(PonderLevel world) {
		if (entity == null) {
			entity = pose.create(world);
			entity.rotationYaw = entity.prevRotationYaw = 180;
		}
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		ensureEntity(scene.getWorld());
		entity.ticksExisted++;
		entity.prevRotationYawHead = entity.rotationYawHead;
		entity.oFlapSpeed = entity.flapSpeed;
		entity.oFlap = entity.flap;
		entity.onGround = true;
		entity.prevPosX = entity.posX;
		entity.prevPosY = entity.posY;
		entity.prevPosZ = entity.posZ;
		entity.prevRotationYaw = entity.rotationYaw;
		entity.prevRotationPitch = entity.rotationPitch;
		pose.tick(scene, entity, location);
		entity.lastTickPosX = entity.posX;
		entity.lastTickPosY = entity.posY;
		entity.lastTickPosZ = entity.posZ;
		entity.flap += entity.flapSpeed * 2;
	}

	@Override
	public void setPositionOffset(Vec3d position, boolean immediate) {
		if (entity == null)
			return;
		entity.setPosition(position.x, position.y, position.z);
		if (!immediate)
			return;
		entity.prevPosX = position.x;
		entity.prevPosY = position.y;
		entity.prevPosZ = position.z;
	}

	@Override
	public void setRotation(Vec3d eulers, boolean immediate) {
		if (entity == null)
			return;
		entity.rotationPitch = (float) eulers.x;
		entity.rotationYaw = (float) eulers.y;
		if (!immediate)
			return;
		entity.prevRotationPitch = entity.rotationPitch;
		entity.prevRotationYaw = entity.rotationYaw;
	}

	@Override
	public Vec3d getPositionOffset() {
		return entity != null ? new Vec3d(entity.posX, entity.posY, entity.posZ) : Vec3d.ZERO;
	}

	@Override
	public Vec3d getRotation() {
		return entity != null ? new Vec3d(entity.rotationPitch, entity.rotationYaw, 0) : Vec3d.ZERO;
	}

	@Override
	protected void renderLast(PonderLevel world, float fade, float pt) {
		ensureEntity(world);
		GlStateManager.pushMatrix();
		GlStateManager.translate(location.x, location.y, location.z);
		GlStateManager.translate(entity.prevPosX + (entity.posX - entity.prevPosX) * pt,
			entity.prevPosY + (entity.posY - entity.prevPosY) * pt, entity.prevPosZ + (entity.posZ - entity.prevPosZ) * pt);
		float angle = entity.prevRotationYaw + AngleHelper.getShortestAngleDiff(entity.prevRotationYaw, entity.rotationYaw) * pt;
		GlStateManager.rotate(angle, 0, 1, 0);
		SceneRenderHelper.pushFadeLight(lightFromFade(fade));
		RenderHelper.enableStandardItemLighting();
		Minecraft.getMinecraft().getRenderManager().renderEntity(entity, 0, 0, 0, 0, pt, false);
		RenderHelper.disableStandardItemLighting();
		SceneRenderHelper.popFadeLight();
		GlStateManager.popMatrix();
	}

	@Override
	public void setPose(ParrotPose pose) {
		this.pose = pose;
	}
}
