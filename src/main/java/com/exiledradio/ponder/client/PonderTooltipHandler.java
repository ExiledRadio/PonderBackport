package com.exiledradio.ponder.client;

import java.util.List;

import com.exiledradio.ponder.PonderConfig;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.registration.PonderLocalization;
import com.exiledradio.ponder.foundation.ui.NavigatableScreen;
import com.exiledradio.ponder.foundation.ui.PonderUI;
import com.exiledradio.ponder.foundation.ui.ScreenOpener;
import com.exiledradio.ponder.util.Color;
import com.exiledradio.ponder.util.LerpedFloat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** "Hold [W] to Ponder" on tooltips, with the progress bar and border tint while the key is held. */
public final class PonderTooltipHandler {

	private static final int BORDER_A = 0xff5000ff;
	private static final int BORDER_B = 0xff5555ff;
	private static final int BORDER_C = 0xffffffff;

	static final LerpedFloat holdKeyProgress = LerpedFloat.linear().startWithValue(0);
	static ItemStack hoveredStack = ItemStack.EMPTY;
	static ItemStack trackingStack = ItemStack.EMPTY;
	static boolean subject = false;
	static boolean deferTick = false;

	private PonderTooltipHandler() {
	}

	public static void tick() {
		deferTick = true;
	}

	private static void deferredTick() {
		deferTick = false;
		Minecraft mc = Minecraft.getMinecraft();
		GuiScreen currentScreen = mc.currentScreen;

		if (hoveredStack.isEmpty() || trackingStack.isEmpty()) {
			trackingStack = ItemStack.EMPTY;
			holdKeyProgress.startWithValue(0);
			return;
		}

		float value = holdKeyProgress.getValue();
		if (!subject && PonderKeybinds.isPonderDown() && currentScreen != null) {
			if (value >= 1) {
				ItemStack target = trackingStack.copy();
				holdKeyProgress.startWithValue(0);
				hoveredStack = ItemStack.EMPTY;
				trackingStack = ItemStack.EMPTY;
				ScreenOpener.transitionTo(PonderUI.of(target));
				return;
			}
			holdKeyProgress.setValue(Math.min(1, value + Math.max(.25f, value) * .25f));
		} else
			holdKeyProgress.setValue(Math.max(0, value - .05f));

		hoveredStack = ItemStack.EMPTY;
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onTooltip(ItemTooltipEvent event) {
		if (!PonderConfig.enableTooltips || event.getEntityPlayer() == null)
			return;
		ItemStack stack = event.getItemStack();
		updateHovered(stack);

		if (deferTick)
			deferredTick();

		if (trackingStack != stack)
			return;

		float renderPartialTicks = Minecraft.getMinecraft().getRenderPartialTicks();
		String line = subject ? TextFormatting.GREEN + PonderLocalization.ui("subject")
			: makeProgressBar(Math.min(1, holdKeyProgress.getValue(renderPartialTicks) * 8 / 7f));
		List<String> toolTip = event.getToolTip();
		if (toolTip.size() < 2)
			toolTip.add(line);
		else
			toolTip.add(1, line);
	}

	private static void updateHovered(ItemStack stack) {
		Minecraft mc = Minecraft.getMinecraft();
		GuiScreen currentScreen = mc.currentScreen;
		ItemStack prevStack = trackingStack;
		hoveredStack = ItemStack.EMPTY;
		subject = false;

		if (currentScreen instanceof PonderUI) {
			ItemStack uiSubject = ((PonderUI) currentScreen).getSubject();
			if (!uiSubject.isEmpty() && stack.getItem() == uiSubject.getItem())
				subject = true;
		}

		if (stack.isEmpty())
			return;
		if (!PonderIndex.getSceneAccess().doScenesExistFor(stack))
			return;
		if (currentScreen instanceof NavigatableScreen && !(currentScreen instanceof PonderUI) && !subject)
			return; // the index and tag screens open scenes by click

		if (prevStack.isEmpty() || prevStack.getItem() != stack.getItem())
			holdKeyProgress.startWithValue(0);

		hoveredStack = stack;
		trackingStack = stack;
	}

	@SubscribeEvent
	public static void onTooltipColor(RenderTooltipEvent.Color event) {
		if (trackingStack != event.getStack() || trackingStack.isEmpty())
			return;
		if (holdKeyProgress.getValue() == 0)
			return;
		float progress = Math.min(1, holdKeyProgress.getValue(Minecraft.getMinecraft().getRenderPartialTicks()) * 8 / 7f);
		int c = progress < 0.5 ? Color.mix(BORDER_A, BORDER_B, progress * 2) : Color.mix(BORDER_B, BORDER_C, (progress - .5f) * 2);
		event.setBorderStart(c);
		event.setBorderEnd(c);
	}

	private static String makeProgressBar(float progress) {
		String key = PonderKeybinds.PONDER.getDisplayName();
		String holdW = TextFormatting.DARK_GRAY + PonderLocalization.ui("hold_to_ponder",
			TextFormatting.GRAY + key + TextFormatting.DARK_GRAY);
		if (progress > 0) {
			FontRenderer font = Minecraft.getMinecraft().fontRenderer;
			int charWidth = font.getStringWidth("|");
			int tipWidth = font.getStringWidth(holdW);
			int total = Math.max(1, tipWidth / Math.max(1, charWidth));
			int current = (int) (progress * total);
			StringBuilder bars = new StringBuilder();
			bars.append(TextFormatting.GRAY);
			for (int i = 0; i < current; i++)
				bars.append('|');
			if (progress < 1) {
				bars.append(TextFormatting.DARK_GRAY);
				for (int i = current; i < total; i++)
					bars.append('|');
			}
			return bars.toString();
		}
		return holdW;
	}
}
