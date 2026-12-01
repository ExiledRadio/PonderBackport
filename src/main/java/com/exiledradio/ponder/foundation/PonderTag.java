package com.exiledradio.ponder.foundation;

import javax.annotation.Nullable;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.ScreenElement;
import com.exiledradio.ponder.foundation.ui.UIRenderHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class PonderTag implements ScreenElement {

	/** Highlight every tag of a scene. */
	public static final class Highlight {
		public static final ResourceLocation ALL = new ResourceLocation(Ponder.MOD_ID, "_all");
	}

	private final ResourceLocation id;
	@Nullable
	private final ResourceLocation textureIconLocation;
	private final ItemStack itemIcon;
	private final ItemStack mainItem;

	public PonderTag(ResourceLocation id, @Nullable ResourceLocation textureIconLocation, ItemStack itemIcon,
		ItemStack mainItem) {
		this.id = id;
		this.textureIconLocation = textureIconLocation;
		this.itemIcon = itemIcon;
		this.mainItem = mainItem;
	}

	public ResourceLocation getId() {
		return id;
	}

	public ItemStack getMainItem() {
		return mainItem;
	}

	public String getTitle() {
		return PonderIndex.getLangAccess().getTagName(id);
	}

	public String getDescription() {
		return PonderIndex.getLangAccess().getTagDescription(id);
	}

	@Override
	public void render(int x, int y) {
		GlStateManager.pushMatrix();
		GlStateManager.translate(x, y, 0);
		if (textureIconLocation != null) {
			Minecraft.getMinecraft().getTextureManager().bindTexture(textureIconLocation);
			GlStateManager.enableBlend();
			GlStateManager.scale(0.25f, 0.25f, 1);
			Gui.drawModalRectWithCustomSizedTexture(0, 0, 0, 0, 64, 64, 64, 64);
		} else if (!itemIcon.isEmpty())
			UIRenderHelper.renderItem(itemIcon, -2, -2, 0, 1.25f);
		GlStateManager.popMatrix();
	}

	@Override
	public boolean equals(Object other) {
		return this == other || other instanceof PonderTag && id.equals(((PonderTag) other).id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}
}
