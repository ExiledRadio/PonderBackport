package com.exiledradio.ponder.foundation.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.PonderTag;
import com.exiledradio.ponder.foundation.registration.PonderLocalization;
import com.exiledradio.ponder.util.Color;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Everything in one tag: its description and a button per item. */
public class PonderTagScreen extends NavigatableScreen {

	private final PonderTag tag;
	private final List<ItemStack> items = new ArrayList<>();
	private final List<PonderButton> buttons = new ArrayList<>();
	private ItemStack hovered = ItemStack.EMPTY;
	private int itemAreaTop;

	public PonderTagScreen(PonderTag tag) {
		this.tag = tag;
	}

	@Override
	public void initGui() {
		super.initGui();
		items.clear();
		buttons.clear();
		for (ResourceLocation id : PonderIndex.getTagAccess().getItems(tag)) {
			Item item = Item.REGISTRY.getObject(id);
			if (item != null)
				items.add(new ItemStack(item));
		}
		int rowLength = Math.max(1, Math.min(items.size(), 9));
		int spacing = 28;
		itemAreaTop = height / 2 - 10;
		int startX = width / 2 - (rowLength * spacing) / 2 + 4;
		for (int i = 0; i < items.size(); i++) {
			ItemStack stack = items.get(i);
			int bx = startX + (i % rowLength) * spacing;
			int by = itemAreaTop + (i / rowLength) * spacing;
			PonderButton b = new PonderButton(bx, by).showing(stack);
			boolean hasScenes = PonderIndex.getSceneAccess().doScenesExistFor(stack);
			b.active = hasScenes;
			b.withCallback(() -> ScreenOpener.transitionTo(PonderUI.of(stack, tag)));
			buttons.add(b);
		}
	}

	@Override
	protected void initBackTrackIcon(PonderButton backTrack) {
		backTrack.showingTag(tag);
	}

	@Override
	public boolean isEquivalentTo(GuiScreen other) {
		return other instanceof PonderTagScreen && ((PonderTagScreen) other).tag.equals(tag);
	}

	@Override
	protected void tick() {
		buttons.forEach(PonderButton::tick);
	}

	@Override
	protected void renderWindow(int mouseX, int mouseY, float partialTicks) {
		GlStateManager.disableDepth();
		int x = 55, y = 19;
		GlStateManager.pushMatrix();
		GlStateManager.translate(x, y, 400);
		String title = tag.getTitle();
		UIRenderHelper.streak(0, 13, 26, 70 + fontRenderer.getStringWidth(title));
		UIRenderHelper.drawBox(-34, 2, 30, 30, 100, UIRenderHelper.BACKGROUND_FLAT, PonderUI.COLOR_IDLE[0],
			PonderUI.COLOR_IDLE[1], 1);
		GlStateManager.pushMatrix();
		GlStateManager.translate(-33, 3, 150);
		GlStateManager.scale(2, 2, 1);
		tag.render(0, 0);
		GlStateManager.popMatrix();
		fontRenderer.drawString(PonderLocalization.ui("pondering_tag"), 4, 6, UIRenderHelper.COLOR_TEXT_DARKER, false);
		fontRenderer.drawString(title, 4, 20, UIRenderHelper.COLOR_TEXT, false);
		GlStateManager.popMatrix();

		String desc = tag.getDescription();
		int descWidth = Math.min(width - 100, 300);
		List<String> lines = fontRenderer.listFormattedStringToWidth(desc, descWidth);
		int descY = itemAreaTop - 30 - lines.size() * 9;
		int boxWidth = 0;
		for (String l : lines)
			boxWidth = Math.max(boxWidth, fontRenderer.getStringWidth(l));
		UIRenderHelper.drawBox(width / 2 - boxWidth / 2, descY, boxWidth, lines.size() * 9, 100,
			UIRenderHelper.BACKGROUND_TRANSPARENT, PonderUI.COLOR_IDLE[0], PonderUI.COLOR_IDLE[1], 1);
		GlStateManager.pushMatrix();
		GlStateManager.translate(0, 0, 200);
		for (int i = 0; i < lines.size(); i++)
			fontRenderer.drawString(lines.get(i), width / 2 - boxWidth / 2, descY + i * 9, UIRenderHelper.COLOR_TEXT, false);
		String associated = PonderLocalization.ui("associated");
		fontRenderer.drawString(associated, width / 2 - fontRenderer.getStringWidth(associated) / 2, itemAreaTop - 16,
			UIRenderHelper.COLOR_TEXT_DARKER, false);
		GlStateManager.popMatrix();

		hovered = ItemStack.EMPTY;
		for (int i = 0; i < buttons.size(); i++) {
			PonderButton b = buttons.get(i);
			b.render(mouseX, mouseY, partialTicks);
			if (b.isMouseOver(mouseX, mouseY))
				hovered = items.get(i);
		}
		if (!hovered.isEmpty()) {
			GlStateManager.pushMatrix();
			GlStateManager.translate(0, 0, 600);
			renderToolTip(hovered, mouseX, mouseY);
			GlStateManager.popMatrix();
			GlStateManager.disableLighting();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
		for (PonderButton b : new ArrayList<>(buttons))
			if (b.mouseClicked(mouseX, mouseY, mouseButton))
				return;
		super.mouseClicked(mouseX, mouseY, mouseButton);
	}

	protected static int dim(int color, float f) {
		return Color.scaleAlpha(color, f);
	}
}
