package com.exiledradio.ponder.foundation.element;

import javax.annotation.Nullable;

import com.exiledradio.ponder.api.element.MinecartElement;
import com.exiledradio.ponder.api.level.PonderLevel;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.render.SceneRenderHelper;
import com.exiledradio.ponder.util.LerpedFloat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.math.Vec3d;

public class MinecartElementImpl extends AnimatedSceneElementBase implements MinecartElement {

	private final Vec3d location;
	private final LerpedFloat rotation;
	@Nullable
	private EntityMinecart entity;
	private final MinecartConstructor constructor;
	private final float initialRotation;

	public MinecartElementImpl(Vec3d location, float rotation, MinecartConstructor constructor) {
		initialRotation = rotation;
		this.location = location.add(0, 1 / 16f, 0);
		this.constructor = constructor;
		this.rotation = LerpedFloat.angular().startWithValue(rotation);
	}

	@Override
	public void reset(PonderScene scene) {
		super.reset(scene);
		if (entity != null) {
			entity.setPosition(0, 0, 0);
			entity.prevPosX = entity.prevPosY = entity.prevPosZ = 0;
			entity.lastTickPosX = entity.lastTickPosY = entity.lastTickPosZ = 0;
		}
		rotation.startWithValue(initialRotation);
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		if (entity == null)
			entity = constructor.create(scene.getWorld(), 0, 0, 0);
		entity.ticksExisted++;
		entity.onGround = true;
		entity.prevPosX = entity.lastTickPosX = entity.posX;
		entity.prevPosY = entity.lastTickPosY = entity.posY;
		entity.prevPosZ = entity.lastTickPosZ = entity.posZ;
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
	public void setRotation(float angle, boolean immediate) {
		if (entity == null)
			return;
		rotation.setValue(angle);
		if (immediate)
			rotation.startWithValue(angle);
	}

	@Override
	public Vec3d getPositionOffset() {
		return entity != null ? new Vec3d(entity.posX, entity.posY, entity.posZ) : Vec3d.ZERO;
	}

	@Override
	public Vec3d getRotation() {
		return new Vec3d(0, rotation.getValue(), 0);
	}

	@Override
	protected void renderLast(PonderLevel world, float fade, float pt) {
		if (entity == null)
			entity = constructor.create(world, 0, 0, 0);
		GlStateManager.pushMatrix();
		GlStateManager.translate(location.x, location.y, location.z);
		GlStateManager.translate(entity.prevPosX + (entity.posX - entity.prevPosX) * pt,
			entity.prevPosY + (entity.posY - entity.prevPosY) * pt, entity.prevPosZ + (entity.posZ - entity.prevPosZ) * pt);
		GlStateManager.rotate(rotation.getValue(pt), 0, 1, 0);
		SceneRenderHelper.pushFadeLight(lightFromFade(fade));
		RenderHelper.enableStandardItemLighting();
		Minecraft.getMinecraft().getRenderManager().renderEntity(entity, 0, 0, 0, 0, pt, false);
		RenderHelper.disableStandardItemLighting();
		SceneRenderHelper.popFadeLight();
		GlStateManager.popMatrix();
	}
}
