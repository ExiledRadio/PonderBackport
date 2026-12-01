package com.exiledradio.ponder.foundation.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.PonderConfig;
import com.exiledradio.ponder.api.Pointing;
import com.exiledradio.ponder.api.registration.StoryBoardEntry.SceneOrderingEntry;
import com.exiledradio.ponder.api.registration.StoryBoardEntry.SceneOrderingType;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.PonderScene;
import com.exiledradio.ponder.foundation.PonderTag;
import com.exiledradio.ponder.foundation.element.TextWindowElement;
import com.exiledradio.ponder.foundation.registration.PonderLocalization;
import com.exiledradio.ponder.foundation.render.SceneRenderHelper;
import com.exiledradio.ponder.util.Color;
import com.exiledradio.ponder.util.LerpedFloat;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.structure.StructureBoundingBox;

/** The scene viewer. */
public class PonderUI extends NavigatableScreen {

	public static int ponderTicks;
	public static float ponderPartialTicksPaused;

	public static final int[] COLOR_IDLE = {0x40ffeedd, 0x20ffeedd};
	public static final int[] COLOR_HOVER = {0x70ffffff, 0x30ffffff};
	public static final int[] COLOR_HIGHLIGHT = {0xf0ffeedd, 0x60ffeedd};

	private final List<PonderScene> scenes;
	private final List<PonderTag> tags;
	private final List<PonderButton> tagButtons = new ArrayList<>();
	private final List<LerpedFloat> tagFades = new ArrayList<>();
	private final LerpedFloat fadeIn;
	ItemStack stack;

	private boolean userViewMode;
	private boolean identifyMode;
	private ItemStack hoveredTooltipItem = ItemStack.EMPTY;
	@Nullable
	private BlockPos hoveredBlockPos;
	@Nullable
	private BlockPos copiedBlockPos;

	private final LerpedFloat finishingFlash;
	private final LerpedFloat nextUp;
	private int finishingFlashWarmup = 0;
	private int nextUpWarmup = 0;

	private final LerpedFloat lazyIndex;
	private int index = 0;
	@Nullable
	private PonderTag referredToByTag;

	private final List<PonderButton> buttons = new ArrayList<>();
	private PonderButton left, right, scan, close, replay, slowMode, userMode;
	private PonderProgressBar progressBar;
	private int skipCooling = 0;

	private int extendedTickLength = 0;
	private int extendedTickTimer = 0;

	public static PonderUI of(ResourceLocation id) {
		return new PonderUI(PonderIndex.getSceneAccess().compile(id), new ItemStack(
			net.minecraft.item.Item.REGISTRY.getObject(id)));
	}

	public static PonderUI of(ItemStack item) {
		return new PonderUI(PonderIndex.getSceneAccess().compile(item), item);
	}

	public static PonderUI of(ItemStack item, PonderTag tag) {
		PonderUI ui = of(item);
		ui.referredToByTag = tag;
		return ui;
	}

	protected PonderUI(List<PonderScene> scenes, ItemStack subject) {
		this.stack = subject.isEmpty() ? subject : subject.copy();
		if (!stack.isEmpty())
			stack.setCount(1);
		ResourceLocation location = scenes.isEmpty() ? null : scenes.get(0).getLocation();
		tags = location == null ? new ArrayList<>() : new ArrayList<>(PonderIndex.getTagAccess().getTags(location));
		List<PonderScene> ordered;
		try {
			ordered = orderScenes(scenes);
		} catch (Exception e) {
			Ponder.LOGGER.warn("Unable to sort Ponder scenes, using registration order", e);
			ordered = scenes;
		}
		this.scenes = new ArrayList<>(ordered);
		if (this.scenes.isEmpty())
			this.scenes.addAll(PonderIndex.getSceneAccess().compileEmpty());

		lazyIndex = LerpedFloat.linear().startWithValue(index);
		fadeIn = LerpedFloat.linear().startWithValue(0).chase(1, .1f, LerpedFloat.Chaser.EXP);
		finishingFlash = LerpedFloat.linear().startWithValue(0).chase(0, .1f, LerpedFloat.Chaser.EXP);
		nextUp = LerpedFloat.linear().startWithValue(0).chase(0, .4f, LerpedFloat.Chaser.EXP);
	}

	/** Orders scenes by their orderBefore/orderAfter entries, keeping registration order otherwise. */
	private static List<PonderScene> orderScenes(List<PonderScene> scenes) {
		boolean anyOrdering = scenes.stream().anyMatch(s -> !s.getOrderingEntries().isEmpty());
		if (!anyOrdering)
			return scenes;
		Map<ResourceLocation, PonderScene> lookup = new HashMap<>();
		scenes.forEach(s -> lookup.put(s.getId(), s));
		Map<PonderScene, Set<PonderScene>> after = new LinkedHashMap<>();
		scenes.forEach(s -> after.put(s, new LinkedHashSet<>()));
		List<PonderScene> unordered = new ArrayList<>();
		for (PonderScene s : scenes)
			if (s.getOrderingEntries().isEmpty())
				unordered.add(s);
		for (int i = 1; i < unordered.size(); i++)
			after.get(unordered.get(i - 1)).add(unordered.get(i));
		for (PonderScene s : scenes)
			for (SceneOrderingEntry entry : s.getOrderingEntries()) {
				PonderScene other = lookup.get(entry.sceneId());
				if (other == null)
					continue;
				if (entry.type() == SceneOrderingType.BEFORE)
					after.get(s).add(other);
				else
					after.get(other).add(s);
			}
		List<PonderScene> result = new ArrayList<>();
		Set<PonderScene> visited = new HashSet<>();
		Set<PonderScene> visiting = new HashSet<>();
		List<PonderScene> nodes = new ArrayList<>(scenes);
		Collections.reverse(nodes);
		for (PonderScene node : nodes)
			if (!visit(node, after, visited, visiting, result))
				throw new IllegalArgumentException("Scene ordering has a cycle");
		Collections.reverse(result);
		return result;
	}

	private static boolean visit(PonderScene node, Map<PonderScene, Set<PonderScene>> after, Set<PonderScene> visited,
		Set<PonderScene> visiting, List<PonderScene> result) {
		if (visiting.contains(node))
			return false;
		if (visited.contains(node))
			return true;
		visiting.add(node);
		for (PonderScene next : after.get(node))
			if (!visit(next, after, visited, visiting, result))
				return false;
		visiting.remove(node);
		visited.add(node);
		result.add(node);
		return true;
	}

	@Override
	public void initGui() {
		super.initGui();
		buttons.clear();
		tagButtons.clear();
		tagFades.clear();

		for (PonderTag t : tags) {
			int i = tagButtons.size();
			PonderButton b = new PonderButton(31, 81 + i * 30).showingTag(t)
				.withCallback(() -> ScreenOpener.transitionTo(new PonderTagScreen(t)));
			buttons.add(b);
			tagButtons.add(b);
			tagFades.add(LerpedFloat.linear().startWithValue(0).chase(0, .05f, LerpedFloat.Chaser.exp(.1)));
		}

		GameSettings bindings = mc.gameSettings;
		int spacing = 8;
		int bX = (width - 20) / 2 - (70 + 2 * spacing);
		int bY = height - 20 - 31;

		int pX = (width / 2) - 110;
		int pY = bY + 20 + 4;
		int pW = width - 2 * pX;
		progressBar = new PonderProgressBar(this, pX, pY, pW, 1);

		buttons.add(scan = new PonderButton(bX, bY).withShortcut(bindings.keyBindDrop)
			.showing(PonderGuiTextures.ICON_PONDER_IDENTIFY).withCallback(() -> {
				identifyMode = !identifyMode;
				if (!identifyMode)
					scenes.get(index).deselect();
				else
					ponderPartialTicksPaused = getUIPartialTicks();
			}));
		scan.z = 600;

		buttons.add(slowMode = new PonderButton(width - 20 - 31, bY).showing(PonderGuiTextures.ICON_PONDER_SLOW_MODE)
			.withCallback(() -> setComfyReadingEnabled(!isComfyReadingEnabled())));

		if (PonderIndex.editingModeActive())
			buttons.add(userMode = new PonderButton(width - 50 - 31, bY).showing(PonderGuiTextures.ICON_PONDER_USER_MODE)
				.withCallback(() -> userViewMode = !userViewMode));

		bX += 50 + spacing;
		buttons.add(left = new PonderButton(bX, bY).withShortcut(bindings.keyBindLeft)
			.showing(PonderGuiTextures.ICON_PONDER_LEFT).withCallback(() -> scroll(false)));
		bX += 20 + spacing;
		buttons.add(close = new PonderButton(bX, bY).withShortcut(bindings.keyBindInventory)
			.showing(PonderGuiTextures.ICON_PONDER_CLOSE).withCallback(PonderUI::closeAll));
		bX += 20 + spacing;
		buttons.add(right = new PonderButton(bX, bY).withShortcut(bindings.keyBindRight)
			.showing(PonderGuiTextures.ICON_PONDER_RIGHT).withCallback(() -> scroll(true)));
		bX += 50 + spacing;
		buttons.add(replay = new PonderButton(bX, bY).withShortcut(bindings.keyBindBack)
			.showing(PonderGuiTextures.ICON_PONDER_REPLAY).withCallback(this::replay));

		for (PonderButton b : buttons)
			b.fade().startWithValue(fadeIn.getValue());
	}

	/** Leaves Ponder entirely, closing any container screen it was opened from. */
	public static void closeAll() {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
		boolean fromContainer = ScreenOpener.getScreenHistory().stream().anyMatch(s -> s instanceof GuiContainer);
		for (GuiScreen s : ScreenOpener.getScreenHistory())
			if (s instanceof PonderUI)
				((PonderUI) s).scenes.forEach(PonderScene::releaseRenderResources);
		ScreenOpener.clearStack();
		if (fromContainer && mc.player != null)
			mc.player.closeScreen();
		else
			mc.displayGuiScreen(null);
	}

	@Override
	protected void initBackTrackIcon(PonderButton backTrack) {
		backTrack.showing(stack);
	}

	@Override
	public boolean isEquivalentTo(GuiScreen other) {
		return other instanceof PonderUI && !stack.isEmpty() && ItemStack.areItemsEqual(((PonderUI) other).stack, stack);
	}

	@Override
	protected void tick() {
		if (skipCooling > 0)
			skipCooling--;

		if (referredToByTag != null) {
			for (int i = 0; i < scenes.size(); i++) {
				PonderScene ponderScene = scenes.get(i);
				if (!ponderScene.getTags().contains(referredToByTag))
					continue;
				if (i == index)
					break;
				scenes.get(index).fadeOut();
				index = i;
				scenes.get(index).begin();
				lazyIndex.chase(index, 1 / 4f, LerpedFloat.Chaser.EXP);
				identifyMode = false;
				break;
			}
			referredToByTag = null;
		}

		lazyIndex.tickChaser();
		fadeIn.tickChaser();
		finishingFlash.tickChaser();
		nextUp.tickChaser();
		progressBar.tick();
		buttons.forEach(PonderButton::tick);
		PonderScene activeScene = scenes.get(index);

		extendedTickLength = 0;
		if (isComfyReadingEnabled())
			activeScene.forEachVisible(TextWindowElement.class, twe -> extendedTickLength = 2);

		if (extendedTickTimer == 0) {
			if (!identifyMode) {
				ponderTicks++;
				if (skipCooling == 0)
					activeScene.tick();
			}
			if (!identifyMode) {
				float lazyIndexValue = lazyIndex.getValue();
				if (Math.abs(lazyIndexValue - index) > 1 / 512f)
					scenes.get(lazyIndexValue < index ? index - 1 : index + 1).tick();
			}
			extendedTickTimer = extendedTickLength;
		} else
			extendedTickTimer--;

		if (activeScene.getCurrentTime() == activeScene.getTotalTime() - 1) {
			finishingFlashWarmup = 30;
			nextUpWarmup = 50;
		}
		if (finishingFlashWarmup > 0) {
			finishingFlashWarmup--;
			if (finishingFlashWarmup == 0) {
				finishingFlash.setValue(1);
				finishingFlash.setValue(1);
			}
		}
		if (nextUpWarmup > 0) {
			nextUpWarmup--;
			if (nextUpWarmup == 0)
				nextUp.updateChaseTarget(1);
		}
	}

	public PonderScene getActiveScene() {
		return scenes.get(index);
	}

	public void seekToTime(int time) {
		if (getActiveScene().getCurrentTime() > time)
			replay();
		getActiveScene().seekToTime(time);
		if (time != 0)
			coolDownAfterSkip();
	}

	private void updateIdentifiedItem(PonderScene activeScene, int mouseX, int mouseY) {
		hoveredTooltipItem = ItemStack.EMPTY;
		hoveredBlockPos = null;
		if (!identifyMode)
			return;
		PonderScene.SceneTransform t = activeScene.getTransform();
		Vec3d vec1 = t.screenToScene(mouseX, mouseY, 1000, 0);
		Vec3d vec2 = t.screenToScene(mouseX, mouseY, -100, 0);
		Pair<ItemStack, BlockPos> pair = activeScene.rayTraceScene(vec1, vec2);
		hoveredTooltipItem = pair.getLeft();
		hoveredBlockPos = pair.getRight();
	}

	@Override
	protected boolean mouseScrolled(int mouseX, int mouseY, int direction) {
		return scroll(direction > 0);
	}

	protected void replay() {
		identifyMode = false;
		PonderScene scene = scenes.get(index);
		if (isShiftKeyDown()) {
			ResourceLocation location = scene.getLocation();
			PonderIndex.reload();
			scenes.forEach(PonderScene::releaseRenderResources);
			scenes.clear();
			scenes.addAll(PonderIndex.getSceneAccess().compile(location, stack));
			if (scenes.isEmpty())
				scenes.addAll(PonderIndex.getSceneAccess().compileEmpty());
			index = Math.min(index, scenes.size() - 1);
			lazyIndex.startWithValue(index);
			scene = scenes.get(index);
		}
		scene.begin();
	}

	protected boolean scroll(boolean forward) {
		int prevIndex = index;
		index = forward ? index + 1 : index - 1;
		index = MathHelper.clamp(index, 0, scenes.size() - 1);
		if (prevIndex != index) {
			scenes.get(prevIndex).fadeOut();
			scenes.get(index).begin();
			lazyIndex.chase(index, 1 / 4f, LerpedFloat.Chaser.EXP);
			identifyMode = false;
			return true;
		}
		index = prevIndex;
		return false;
	}

	@Override
	protected void renderWindow(int mouseX, int mouseY, float partialTicks) {
		partialTicks = getPartialTicks();
		updateIdentifiedItem(getActiveScene(), mouseX, mouseY);
		GlStateManager.enableBlend();
		renderVisibleScenes(skipCooling > 0 ? 0 : identifyMode ? ponderPartialTicksPaused : partialTicks);
		renderWidgets(mouseX, mouseY, identifyMode ? ponderPartialTicksPaused : partialTicks);
	}

	protected void renderVisibleScenes(float partialTicks) {
		renderScene(index, partialTicks);
		float lazyIndexValue = lazyIndex.getValue(partialTicks);
		if (Math.abs(lazyIndexValue - index) > 1 / 512f)
			renderScene(lazyIndexValue < index ? index - 1 : index + 1, partialTicks);
	}

	protected void renderScene(int i, float partialTicks) {
		PonderScene scene = scenes.get(i);
		double value = lazyIndex.getValue(getUIPartialTicks());
		double diff = i - value;
		double slide = (200 + (600 - 200) * diff * diff) * diff;

		GlStateManager.matrixMode(GL11.GL_PROJECTION);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		GlStateManager.ortho(0, width, height, 0, -8000, 8000);
		GlStateManager.matrixMode(GL11.GL_MODELVIEW);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);

		SceneRenderHelper.beginScene();
		scene.getTransform().updateScreenParams(width, height, slide);
		scene.getTransform().apply(partialTicks);
		try {
			scene.renderScene(partialTicks);
		} catch (Exception e) {
			Ponder.LOGGER.error("Ponder scene {} failed to render", scene.getId(), e);
		}

		if (!scene.shouldHidePlatformShadow())
			renderPlateShadow(scene, partialTicks);

		if (PonderIndex.editingModeActive() && !userViewMode)
			renderCoordinateGrid(scene);

		SceneRenderHelper.endScene();
		GlStateManager.popMatrix();
		GlStateManager.matrixMode(GL11.GL_PROJECTION);
		GlStateManager.popMatrix();
		GlStateManager.matrixMode(GL11.GL_MODELVIEW);
		GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
	}

	private void renderPlateShadow(PonderScene scene, float partialTicks) {
		GlStateManager.enableDepth();
		GlStateManager.pushMatrix();
		GlStateManager.translate(scene.getBasePlateOffsetX(), 0, scene.getBasePlateOffsetZ());
		float flash = finishingFlash.getValue(partialTicks) * .9f;
		float alpha = flash;
		flash *= flash;
		flash = ((flash * 2) - 1);
		flash *= flash;
		flash = 1 - flash;
		int size = scene.getBasePlateSize();
		for (int f = 0; f < 4; f++) {
			GlStateManager.translate(size, 0, 0);
			GlStateManager.pushMatrix();
			GlStateManager.translate(0, 0, -1 / 1024f);
			if (flash > 0) {
				GlStateManager.pushMatrix();
				GlStateManager.scale(1, .5f + flash * .75f, 1);
				UIRenderHelper.drawGradientRect(0, -size, 1, 0, 0, Color.scaleAlpha(0xaac6ffc9, alpha), 0x00c6ffc9);
				GlStateManager.popMatrix();
			}
			GlStateManager.translate(0, 0, 2 / 1024f);
			UIRenderHelper.drawGradientRect(0, -size, 0, 0, -4, 0x66000000, 0x00000000);
			GlStateManager.popMatrix();
			GlStateManager.rotate(-90, 0, 1, 0);
		}
		GlStateManager.popMatrix();
	}

	private void renderCoordinateGrid(PonderScene scene) {
		StructureBoundingBox bounds = scene.getBounds();
		GlStateManager.disableDepth();
		GlStateManager.pushMatrix();
		GlStateManager.scale(-1, -1, 1);
		GlStateManager.scale(1 / 16f, 1 / 16f, 1 / 16f);
		GlStateManager.translate(1, -8, -1 / 64f);

		GlStateManager.pushMatrix();
		GlStateManager.translate(4, -3, 0);
		for (int x = 0; x <= bounds.getXSize(); x++) {
			GlStateManager.translate(-16, 0, 0);
			fontRenderer.drawString(x == bounds.getXSize() ? "x" : "" + x, 0, 0, 0xFFFFFFFF, false);
		}
		GlStateManager.popMatrix();

		GlStateManager.pushMatrix();
		GlStateManager.scale(-1, 1, 1);
		GlStateManager.translate(0, -3, -4);
		GlStateManager.rotate(-90, 0, 1, 0);
		GlStateManager.translate(-8, -2, 2 / 64f);
		for (int z = 0; z <= bounds.getZSize(); z++) {
			GlStateManager.translate(16, 0, 0);
			fontRenderer.drawString(z == bounds.getZSize() ? "z" : "" + z, 0, 0, 0xFFFFFFFF, false);
		}
		GlStateManager.popMatrix();

		GlStateManager.pushMatrix();
		GlStateManager.translate(bounds.getXSize() * -8, 0, bounds.getZSize() * 8);
		GlStateManager.rotate(-90, 0, 1, 0);
		for (EnumFacing d : EnumFacing.HORIZONTALS) {
			GlStateManager.rotate(90, 0, 1, 0);
			GlStateManager.pushMatrix();
			GlStateManager.translate(0, 0, bounds.getZSize() * 16);
			GlStateManager.rotate(-90, 1, 0, 0);
			fontRenderer.drawString(d.getName().substring(0, 1).toUpperCase(), 0, 0, 0x66FFFFFF, false);
			fontRenderer.drawString("|", 2, 10, 0x44FFFFFF, false);
			fontRenderer.drawString(".", 2, 14, 0x22FFFFFF, false);
			GlStateManager.popMatrix();
		}
		GlStateManager.popMatrix();
		GlStateManager.popMatrix();
	}

	protected void renderWidgets(int mouseX, int mouseY, float partialTicks) {
		GlStateManager.disableDepth();
		float fade = fadeIn.getValue(partialTicks);
		float lazyIndexValue = lazyIndex.getValue(partialTicks);
		float indexDiff = lazyIndexValue - index;
		PonderScene activeScene = scenes.get(index);
		PonderScene nextScene = scenes.size() > index + 1 ? scenes.get(index + 1) : null;

		boolean noWidgetsHovered = true;
		for (PonderButton b : buttons)
			noWidgetsHovered &= !b.isMouseOver(mouseX, mouseY);
		if (backTrack != null)
			noWidgetsHovered &= !backTrack.isMouseOver(mouseX, mouseY);

		int tooltipColor = UIRenderHelper.COLOR_TEXT_DARKER;
		renderSceneInformation(fade, indexDiff, activeScene, tooltipColor);

		if (identifyMode) {
			scan.flash();
		} else
			scan.dim();

		if (userMode != null) {
			if (userViewMode)
				userMode.flash();
			else
				userMode.dim();
		}

		if (isComfyReadingEnabled())
			slowMode.flash();
		else
			slowMode.dim();

		renderSceneOverlay(partialTicks, lazyIndexValue, Math.abs(indexDiff));
		renderNextUp(partialTicks, nextScene);

		for (PonderButton b : buttons)
			b.fade().startWithValue(fade);

		if (index == 0 || index == 1 && lazyIndexValue < index)
			left.fade().startWithValue(Math.min(fade, lazyIndexValue));
		if (index == scenes.size() - 1 || index == scenes.size() - 2 && lazyIndexValue > index)
			right.fade().startWithValue(Math.min(fade, scenes.size() - lazyIndexValue - 1));

		if (activeScene.isFinished())
			right.flash();
		else {
			right.dim();
			nextUp.updateChaseTarget(0);
		}

		int c1 = Color.withAlpha(UIRenderHelper.COLOR_NAV_ARROW[0], 0x40);
		int c2 = Color.withAlpha(UIRenderHelper.COLOR_NAV_ARROW[0], 0x20);
		int c3 = Color.withAlpha(UIRenderHelper.COLOR_NAV_ARROW[0], 0x10);
		UIRenderHelper.breadcrumbArrow(width / 2 - 20, height - 51, 0, 20, 20, 5, c1, c2);
		UIRenderHelper.breadcrumbArrow(width / 2 + 20, height - 51, 0, -20, 20, -5, c1, c2);
		UIRenderHelper.breadcrumbArrow(width / 2 - 90, height - 51, 0, 70, 20, 5, c1, c3);
		UIRenderHelper.breadcrumbArrow(width / 2 + 90, height - 51, 0, -70, 20, -5, c1, c3);

		progressBar.render(mouseX, mouseY, partialTicks);
		for (PonderButton b : buttons)
			if (!tagButtons.contains(b))
				b.render(mouseX, mouseY, partialTicks);

		List<PonderTag> sceneTags = activeScene.getTags();
		boolean highlightAll = sceneTags.stream().anyMatch(tag -> PonderTag.Highlight.ALL.equals(tag.getId()));
		for (int i = 0; i < tagButtons.size(); i++) {
			PonderTag tag = tags.get(i);
			LerpedFloat chase = tagFades.get(i);
			PonderButton button = tagButtons.get(i);
			chase.updateChaseTarget(button.isMouseOver(mouseX, mouseY) ? 1 : 0);
			chase.tickChaser();
			if (highlightAll || sceneTags.contains(tag))
				button.flash();
			else
				button.dim();

			int x = button.x + button.width + 4;
			int y = button.y - 2;
			float fadedWidth = 200 * chase.getValue(partialTicks);
			if (fadedWidth > 1) {
				GlStateManager.pushMatrix();
				GlStateManager.translate(x, y + 5 * (1 - fade), 800);
				UIRenderHelper.streak(0, 12, 26, (int) fadedWidth);
				int scale = new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor();
				GL11.glEnable(GL11.GL_SCISSOR_TEST);
				GL11.glScissor(x * scale, 0, (int) (fadedWidth * scale), mc.displayHeight);
				fontRenderer.drawString(tag.getTitle(), 3, 8, UIRenderHelper.COLOR_TEXT_ACCENT, false);
				GL11.glDisable(GL11.GL_SCISSOR_TEST);
				GlStateManager.popMatrix();
			}
			button.render(mouseX, mouseY, partialTicks);
		}

		if (identifyMode && noWidgetsHovered && mouseY < height - 80) {
			GlStateManager.pushMatrix();
			GlStateManager.translate(0, 0, 100);
			if (hoveredTooltipItem.isEmpty()) {
				String key = "[" + GameSettings.getKeyDisplayString(mc.gameSettings.keyBindDrop.getKeyCode()) + "]";
				String text = PonderLocalization.ui("identify_mode", key);
				List<String> lines = new ArrayList<>();
				for (String part : text.split("\n"))
					lines.addAll(fontRenderer.listFormattedStringToWidth(part, width / 3));
				drawHoveringText(lines, mouseX, mouseY);
			} else
				renderToolTip(hoveredTooltipItem, mouseX, mouseY);
			if (hoveredBlockPos != null && PonderIndex.editingModeActive() && !userViewMode) {
				boolean copied = hoveredBlockPos.equals(copiedBlockPos);
				String coords = (copied ? "§a" : "§6") + hoveredBlockPos.getX() + ", " + hoveredBlockPos.getY()
					+ ", " + hoveredBlockPos.getZ();
				drawHoveringText(Collections.singletonList(coords), mouseX, mouseY - 15);
			}
			GlStateManager.popMatrix();
			GlStateManager.disableLighting();
			GlStateManager.disableDepth();
		}

		renderHoverTooltips(tooltipColor);
	}

	private void renderHoverTooltips(int tooltipColor) {
		GlStateManager.pushMatrix();
		GlStateManager.translate(0, 0, 500);
		int tooltipY = height - 16;
		if (scan.isHovered())
			drawCenteredString(PonderLocalization.ui("identify"), scan.x + 10, tooltipY, tooltipColor);
		if (index != 0 && left.isHovered())
			drawCenteredString(PonderLocalization.ui("previous"), left.x + 10, tooltipY, tooltipColor);
		if (close.isHovered())
			drawCenteredString(PonderLocalization.ui("close"), close.x + 10, tooltipY, tooltipColor);
		if (index != scenes.size() - 1 && right.isHovered())
			drawCenteredString(PonderLocalization.ui("next"), right.x + 10, tooltipY, tooltipColor);
		if (replay.isHovered())
			drawCenteredString(PonderLocalization.ui("replay"), replay.x + 10, tooltipY, tooltipColor);
		if (slowMode.isHovered())
			drawCenteredString(PonderLocalization.ui("slow_text"), slowMode.x + 5, tooltipY, tooltipColor);
		if (userMode != null && userMode.isHovered())
			drawCenteredString("Editor View", userMode.x + 10, tooltipY, tooltipColor);
		GlStateManager.popMatrix();
	}

	private void drawCenteredString(String text, int x, int y, int color) {
		fontRenderer.drawString(text, x - fontRenderer.getStringWidth(text) / 2, y, color, true);
	}

	private void renderNextUp(float partialTicks, @Nullable PonderScene nextScene) {
		if (!getActiveScene().isFinished())
			return;
		if (nextScene == null || !nextScene.isNextUpEnabled())
			return;
		if (!(nextUp.getValue() > 1 / 16f))
			return;
		GlStateManager.pushMatrix();
		GlStateManager.translate(right.x + 10, right.y - 6 + nextUp.getValue(partialTicks) * 5, 400);
		String nextUpText = PonderLocalization.ui("next_up");
		int boxWidth = Math.max(fontRenderer.getStringWidth(nextScene.getTitle()),
			fontRenderer.getStringWidth(nextUpText)) + 5;
		renderSpeechBox(0, 0, boxWidth, 20, right.isHovered(), Pointing.DOWN, false);
		GlStateManager.translate(0, -29, 100);
		drawCenteredString(nextUpText, 0, 0, UIRenderHelper.COLOR_TEXT_DARKER);
		drawCenteredString(nextScene.getTitle(), 0, 10, UIRenderHelper.COLOR_TEXT);
		GlStateManager.popMatrix();
	}

	private void renderSceneOverlay(float partialTicks, float lazyIndexValue, float indexDiff) {
		float scenePT = skipCooling > 0 ? 0 : partialTicks;
		GlStateManager.pushMatrix();
		GlStateManager.translate(0, 0, 100);
		renderOverlay(index, scenePT);
		if (indexDiff > 1 / 512f)
			renderOverlay(lazyIndexValue < index ? index - 1 : index + 1, scenePT);
		GlStateManager.popMatrix();
	}

	private void renderSceneInformation(float fade, float indexDiff, PonderScene activeScene, int tooltipColor) {
		float absoluteIndexDiff = Math.abs(indexDiff);
		int otherIndex = index;
		if (scenes.size() != 1 && absoluteIndexDiff >= 0.01) {
			otherIndex = index + (int) Math.signum(indexDiff);
			if (otherIndex < 0 || otherIndex >= scenes.size())
				return;
		}

		String title = activeScene.getTitle();
		String otherTitle = scenes.get(otherIndex).getTitle();
		int maxTitleWidth = 180;
		int titleWidth = Math.min(fontRenderer.getStringWidth(title), maxTitleWidth);
		int otherTitleWidth = Math.min(fontRenderer.getStringWidth(otherTitle), maxTitleWidth);
		int wrappedTitleHeight = fontRenderer.getWordWrappedHeight(title, maxTitleWidth);
		int otherWrappedTitleHeight = fontRenderer.getWordWrappedHeight(otherTitle, maxTitleWidth);
		int streakHeight = 35 - 9 + (int) (wrappedTitleHeight + (otherWrappedTitleHeight - wrappedTitleHeight) * absoluteIndexDiff);
		int streakWidth = 70 + (int) (titleWidth + (otherTitleWidth - titleWidth) * absoluteIndexDiff);

		GlStateManager.pushMatrix();
		GlStateManager.translate(55, 19, 400);
		UIRenderHelper.streak(0, streakHeight / 2.0, streakHeight, (int) (streakWidth * fade));
		UIRenderHelper.streak(180, streakHeight / 2.0, streakHeight, (int) (30 * fade));
		UIRenderHelper.drawBox(-34, 2, 30, 30, 100, UIRenderHelper.BACKGROUND_FLAT, COLOR_IDLE[0], COLOR_IDLE[1], 1);
		UIRenderHelper.renderItem(stack, -35, 1, 150, 2);

		GlStateManager.translate(4, 6, 200);
		fontRenderer.drawString(PonderLocalization.ui("pondering"), 0, 0, tooltipColor, false);
		GlStateManager.translate(0, 14, 0);
		if (scenes.size() == 1 || absoluteIndexDiff < 0.01) {
			fontRenderer.drawSplitString(title, 0, 0, maxTitleWidth, Color.scaleAlphaForText(UIRenderHelper.COLOR_TEXT, fade));
			GlStateManager.popMatrix();
			return;
		}

		GlStateManager.translate(0, 6, 0);
		GlStateManager.pushMatrix();
		GlStateManager.rotate(indexDiff * -90 + Math.signum(indexDiff) * 90, -1, 0, 0);
		GlStateManager.translate(0, -6, 5);
		fontRenderer.drawSplitString(otherTitle, 0, 0, maxTitleWidth,
			Color.scaleAlphaForText(UIRenderHelper.COLOR_TEXT, absoluteIndexDiff));
		GlStateManager.popMatrix();

		GlStateManager.rotate(indexDiff * -90, -1, 0, 0);
		GlStateManager.translate(0, -6, 5);
		fontRenderer.drawSplitString(title, 0, 0, maxTitleWidth,
			Color.scaleAlphaForText(UIRenderHelper.COLOR_TEXT, 1 - absoluteIndexDiff));
		GlStateManager.popMatrix();
	}

	private void renderOverlay(int i, float partialTicks) {
		if (identifyMode)
			return;
		GlStateManager.pushMatrix();
		scenes.get(i).renderOverlay(this, skipCooling > 0 ? 0 : partialTicks);
		GlStateManager.popMatrix();
	}

	@Override
	protected void mouseClicked(int x, int y, int button) throws IOException {
		if (identifyMode && hoveredBlockPos != null && PonderIndex.editingModeActive()) {
			if (copiedBlockPos != null && button == 1) {
				setClipboardString("util.select().fromTo(" + copiedBlockPos.getX() + ", " + copiedBlockPos.getY()
					+ ", " + copiedBlockPos.getZ() + ", " + hoveredBlockPos.getX() + ", " + hoveredBlockPos.getY() + ", "
					+ hoveredBlockPos.getZ() + ")");
				copiedBlockPos = hoveredBlockPos;
				return;
			}
			if (isShiftKeyDown())
				setClipboardString("util.select().position(" + hoveredBlockPos.getX() + ", " + hoveredBlockPos.getY()
					+ ", " + hoveredBlockPos.getZ() + ")");
			else
				setClipboardString("util.grid().at(" + hoveredBlockPos.getX() + ", " + hoveredBlockPos.getY() + ", "
					+ hoveredBlockPos.getZ() + ")");
			copiedBlockPos = hoveredBlockPos;
			return;
		}
		if (progressBar.mouseClicked(x, y, button))
			return;
		for (PonderButton b : new ArrayList<>(buttons))
			if (b.mouseClicked(x, y, button))
				return;
		super.mouseClicked(x, y, button);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) throws IOException {
		for (PonderButton b : new ArrayList<>(buttons))
			if (b.keyPressed(keyCode))
				return;
		if (keyCode == Keyboard.KEY_ESCAPE) {
			closeAll();
			return;
		}
		super.keyTyped(typedChar, keyCode);
	}

	public net.minecraft.client.gui.FontRenderer getFontRenderer() {
		return fontRenderer;
	}

	public static void renderSpeechBox(int x, int y, int w, int h, boolean highlighted, Pointing pointing,
		boolean returnWithLocalTransform) {
		if (!returnWithLocalTransform)
			GlStateManager.pushMatrix();

		int boxX = x, boxY = y, divotX = x, divotY = y;
		int divotRotation;
		int divotSize = 8;
		int distance = 1;
		int divotRadius = divotSize / 2;
		int[] borderColors = highlighted ? PonderButton.COLOR_HOVER : COLOR_IDLE;
		int c;

		switch (pointing) {
			default:
			case DOWN:
				divotRotation = 0;
				boxX -= w / 2;
				boxY -= h + divotSize + 1 + distance;
				divotX -= divotRadius;
				divotY -= divotSize + distance;
				c = borderColors[1];
				break;
			case LEFT:
				divotRotation = 90;
				boxX += divotSize + 1 + distance;
				boxY -= h / 2;
				divotX += distance;
				divotY -= divotRadius;
				c = Color.mix(borderColors[0], borderColors[1], .5f);
				break;
			case RIGHT:
				divotRotation = 270;
				boxX -= w + divotSize + 1 + distance;
				boxY -= h / 2;
				divotX -= divotSize + distance;
				divotY -= divotRadius;
				c = Color.mix(borderColors[0], borderColors[1], .5f);
				break;
			case UP:
				divotRotation = 180;
				boxX -= w / 2;
				boxY += divotSize + 1 + distance;
				divotX -= divotRadius;
				divotY += distance;
				c = borderColors[0];
				break;
		}

		UIRenderHelper.drawBox(boxX, boxY, w, h, 100, UIRenderHelper.BACKGROUND_FLAT, borderColors[0], borderColors[1], 1);

		GlStateManager.pushMatrix();
		GlStateManager.translate(divotX + divotRadius, divotY + divotRadius, 110);
		GlStateManager.rotate(divotRotation, 0, 0, 1);
		GlStateManager.translate(-divotRadius, -divotRadius, 0);
		PonderGuiTextures.SPEECH_TOOLTIP_BACKGROUND.render(0, 0);
		PonderGuiTextures.SPEECH_TOOLTIP_COLOR.render(0, 0, c);
		GlStateManager.popMatrix();

		if (returnWithLocalTransform) {
			GlStateManager.translate(boxX, boxY, 0);
			return;
		}
		GlStateManager.popMatrix();
	}

	public ItemStack getHoveredTooltipItem() {
		return hoveredTooltipItem;
	}

	public ItemStack getSubject() {
		return stack;
	}

	public static float getPartialTicks() {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
		if (mc.currentScreen instanceof PonderUI) {
			PonderUI ui = (PonderUI) mc.currentScreen;
			if (ui.identifyMode)
				return ponderPartialTicksPaused;
			float pt = ui.getUIPartialTicks();
			return (pt + (ui.extendedTickLength - ui.extendedTickTimer)) / (ui.extendedTickLength + 1);
		}
		return mc.getRenderPartialTicks();
	}

	public void coolDownAfterSkip() {
		skipCooling = 15;
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		hoveredTooltipItem = ItemStack.EMPTY;
		if (!NavigatableScreen.opening)
			scenes.forEach(PonderScene::releaseRenderResources);
	}

	public boolean isComfyReadingEnabled() {
		return PonderConfig.comfyReading;
	}

	public void setComfyReadingEnabled(boolean slowTextMode) {
		PonderConfig.setComfyReading(slowTextMode);
	}
}
