package com.exiledradio.ponder.foundation.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.PonderTag;
import com.exiledradio.ponder.foundation.registration.PonderLocalization;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;

/** The Ponder index: listed tags, then every item that has scenes. */
public class PonderIndexScreen extends NavigatableScreen {

	private final List<PonderButton> tagButtons = new ArrayList<>();
	private final List<PonderButton> itemButtons = new ArrayList<>();
	private final List<PonderTag> tags = new ArrayList<>();
	private final List<ItemStack> items = new ArrayList<>();
	private ItemStack hoveredItem = ItemStack.EMPTY;
	private PonderTag hoveredTag;
	private int tagTop, itemTop;

	@Override
	public void initGui() {
		super.initGui();
		tags.clear();
		items.clear();
		tagButtons.clear();
		itemButtons.clear();
		tags.addAll(PonderIndex.getTagAccess().getListedTags());
		Set<String> seen = new LinkedHashSet<>();
		for (ItemStack stack : PonderIndex.getSceneAccess().getIndexedItems())
			if (seen.add(stack.getItem().getRegistryName() + "@" + stack.getMetadata()))
				items.add(stack);

		int spacing = 28;
		int perRow = Math.max(1, (width - 120) / spacing);
		tagTop = 95;
		int tagRow = Math.min(tags.size(), perRow);
		int startX = width / 2 - (tagRow * spacing) / 2 + 4;
		for (int i = 0; i < tags.size(); i++) {
			PonderTag tag = tags.get(i);
			tagButtons.add(new PonderButton(startX + (i % perRow) * spacing, tagTop + (i / perRow) * spacing)
				.showingTag(tag).withCallback(() -> ScreenOpener.transitionTo(new PonderTagScreen(tag))));
		}
		int tagRows = tags.isEmpty() ? 0 : (tags.size() - 1) / perRow + 1;
		itemTop = tagTop + tagRows * spacing + (tags.isEmpty() ? 0 : 30);
		int itemRow = Math.min(items.size(), perRow);
		startX = width / 2 - (itemRow * spacing) / 2 + 4;
		for (int i = 0; i < items.size(); i++) {
			ItemStack stack = items.get(i);
			itemButtons.add(new PonderButton(startX + (i % perRow) * spacing, itemTop + (i / perRow) * spacing)
				.showing(stack).withCallback(() -> ScreenOpener.transitionTo(PonderUI.of(stack))));
		}
	}

	@Override
	protected void initBackTrackIcon(PonderButton backTrack) {
		backTrack.showing(PonderGuiTextures.LOGO);
	}

	@Override
	public boolean isEquivalentTo(GuiScreen other) {
		return other instanceof PonderIndexScreen;
	}

	@Override
	protected void tick() {
		tagButtons.forEach(PonderButton::tick);
		itemButtons.forEach(PonderButton::tick);
	}

	@Override
	protected void renderWindow(int mouseX, int mouseY, float partialTicks) {
		GlStateManager.disableDepth();
		String title = PonderLocalization.ui("index_title");
		GlStateManager.pushMatrix();
		GlStateManager.translate(55, 19, 400);
		UIRenderHelper.streak(0, 13, 26, 70 + fontRenderer.getStringWidth(title));
		UIRenderHelper.drawBox(-34, 2, 30, 30, 100, UIRenderHelper.BACKGROUND_FLAT, PonderUI.COLOR_IDLE[0],
			PonderUI.COLOR_IDLE[1], 1);
		GlStateManager.pushMatrix();
		GlStateManager.translate(-35, 1, 150);
		PonderGuiTextures.LOGO.render(0, 0);
		GlStateManager.popMatrix();
		fontRenderer.drawString(PonderLocalization.ui("welcome"), 4, 6, UIRenderHelper.COLOR_TEXT_DARKER, false);
		fontRenderer.drawString(title, 4, 20, UIRenderHelper.COLOR_TEXT, false);
		GlStateManager.popMatrix();

		if (!tags.isEmpty()) {
			String desc = PonderLocalization.ui("index_description");
			fontRenderer.drawString(desc, width / 2 - fontRenderer.getStringWidth(desc) / 2, tagTop - 20,
				UIRenderHelper.COLOR_TEXT_DARKER, false);
		}

		hoveredItem = ItemStack.EMPTY;
		hoveredTag = null;
		for (int i = 0; i < tagButtons.size(); i++) {
			PonderButton b = tagButtons.get(i);
			b.render(mouseX, mouseY, partialTicks);
			if (b.isMouseOver(mouseX, mouseY))
				hoveredTag = tags.get(i);
		}
		for (int i = 0; i < itemButtons.size(); i++) {
			PonderButton b = itemButtons.get(i);
			b.render(mouseX, mouseY, partialTicks);
			if (b.isMouseOver(mouseX, mouseY))
				hoveredItem = items.get(i);
		}
		GlStateManager.pushMatrix();
		GlStateManager.translate(0, 0, 600);
		if (!hoveredItem.isEmpty())
			renderToolTip(hoveredItem, mouseX, mouseY);
		else if (hoveredTag != null) {
			List<String> lines = new ArrayList<>();
			lines.add(hoveredTag.getTitle());
			lines.addAll(fontRenderer.listFormattedStringToWidth("§7" + hoveredTag.getDescription(), 200));
			drawHoveringText(lines, mouseX, mouseY);
		}
		GlStateManager.popMatrix();
		GlStateManager.disableLighting();
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
		for (PonderButton b : new ArrayList<>(tagButtons))
			if (b.mouseClicked(mouseX, mouseY, mouseButton))
				return;
		for (PonderButton b : new ArrayList<>(itemButtons))
			if (b.mouseClicked(mouseX, mouseY, mouseButton))
				return;
		super.mouseClicked(mouseX, mouseY, mouseButton);
	}
}
