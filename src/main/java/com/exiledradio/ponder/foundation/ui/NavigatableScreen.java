package com.exiledradio.ponder.foundation.ui;

import java.io.IOException;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.exiledradio.ponder.foundation.registration.PonderLocalization;
import com.exiledradio.ponder.util.Color;
import com.exiledradio.ponder.util.LerpedFloat;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Blocks;

/**
 * Base of the Ponder screens: fade-in, the "Think Back" button to the previous screen, its own tick
 * timing (the game is paused while Ponder is open) and mouse wheel handling.
 */
public abstract class NavigatableScreen extends GuiScreen {

	static boolean opening;

	protected PonderButton backTrack;
	protected final LerpedFloat arrowAnimation = LerpedFloat.linear().startWithValue(1).chase(0, 0.075f,
		LerpedFloat.Chaser.LINEAR);
	private long lastTickNanos = System.nanoTime();

	@Override
	public void initGui() {
		super.initGui();
		backTrack = null;
		GuiScreen previous = ScreenOpener.getBackStepScreen();
		if (previous == null)
			return;
		backTrack = new PonderButton(31, height - 31 - 20).withBackground(UIRenderHelper.BACKGROUND_FLAT)
			.withCallback(ScreenOpener::openPreviousScreen);
		if (previous instanceof NavigatableScreen)
			((NavigatableScreen) previous).initBackTrackIcon(backTrack);
		else if (previous instanceof GuiContainer)
			backTrack.showing(new ItemStack(Blocks.CHEST));
		else
			backTrack.showing(PonderGuiTextures.ICON_DISABLE);
		backTrack.z = 0;
	}

	/** When this screen is the previous one, sets the icon of the current screen's back button. */
	protected abstract void initBackTrackIcon(PonderButton backTrack);

	/** Whether opening {@code other} from here would just reopen the same thing. */
	public boolean isEquivalentTo(GuiScreen other) {
		return false;
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		lastTickNanos = System.nanoTime();
		arrowAnimation.tickChaser();
		if (backTrack != null)
			backTrack.tick();
		tick();
	}

	protected void tick() {
	}

	/** Partial ticks from this screen's own clock, since the game timer stops while paused. */
	public float getUIPartialTicks() {
		float pt = (System.nanoTime() - lastTickNanos) / 50_000_000f;
		return Math.max(0, Math.min(1, pt));
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		float pt = getUIPartialTicks();
		drawBackground();
		renderWindow(mouseX, mouseY, pt);
		renderBackTrack(mouseX, mouseY, pt);
	}

	/** Darker than vanilla's, as in Ponder: the world stays faintly visible behind the scene. */
	protected void drawBackground() {
		if (mc.world == null) {
			drawDefaultBackground();
			return;
		}
		UIRenderHelper.drawGradientRect(-100, 0, 0, width, height, 0xd8080808, 0xf0080808);
	}

	protected abstract void renderWindow(int mouseX, int mouseY, float partialTicks);

	protected void renderBackTrack(int mouseX, int mouseY, float partialTicks) {
		if (backTrack == null)
			return;
		int x = (int) (-9 + (21 + 9) * arrowAnimation.getValue(partialTicks));
		int maxX = backTrack.x + backTrack.width;
		int c1 = UIRenderHelper.COLOR_NAV_ARROW[0], c2 = UIRenderHelper.COLOR_NAV_ARROW[1];
		if (x + 30 < backTrack.x)
			UIRenderHelper.breadcrumbArrow(x + 30, height - 51, 0, maxX - (x + 30), 20, 5, c1, c2);
		UIRenderHelper.breadcrumbArrow(x, height - 51, 0, 30, 20, 5, c1, c2);
		UIRenderHelper.breadcrumbArrow(x - 30, height - 51, 0, 30, 20, 5, c1, c2);

		backTrack.render(mouseX, mouseY, partialTicks);
		if (backTrack.isHovered()) {
			String text = PonderLocalization.ui(ScreenOpener.getBackStepScreen() instanceof NavigatableScreen
				? "think_back" : "exit");
			GlStateManager.pushMatrix();
			GlStateManager.translate(0, 0, 500);
			fontRenderer.drawString(text, 41 - fontRenderer.getStringWidth(text) / 2, height - 16,
				UIRenderHelper.COLOR_TEXT_DARKER, false);
			GlStateManager.popMatrix();
			if (Math.abs(arrowAnimation.getValue() - arrowAnimation.getChaseTarget()) < 1e-4f)
				arrowAnimation.startWithValue(1);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
		if (backTrack != null && backTrack.mouseClicked(mouseX, mouseY, mouseButton))
			return;
		super.mouseClicked(mouseX, mouseY, mouseButton);
	}

	@Override
	public void handleMouseInput() throws IOException {
		super.handleMouseInput();
		int wheel = Mouse.getEventDWheel();
		if (wheel != 0) {
			int mouseX = Mouse.getEventX() * width / mc.displayWidth;
			int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;
			mouseScrolled(mouseX, mouseY, wheel > 0 ? 1 : -1);
		}
	}

	protected boolean mouseScrolled(int mouseX, int mouseY, int direction) {
		return false;
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) throws IOException {
		if (keyCode == Keyboard.KEY_ESCAPE) {
			PonderUI.closeAll();
			return;
		}
		super.keyTyped(typedChar, keyCode);
	}

	protected static int textColor(int argb, float fade) {
		return Color.scaleAlphaForText(argb, fade);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return true;
	}
}
