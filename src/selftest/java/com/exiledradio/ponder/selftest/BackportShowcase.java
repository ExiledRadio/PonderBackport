package com.exiledradio.ponder.selftest;

import com.exiledradio.ponder.api.PonderPalette;
import com.exiledradio.ponder.api.Pointing;
import com.exiledradio.ponder.api.registration.PonderPlugin;
import com.exiledradio.ponder.api.registration.PonderSceneRegistrationHelper;
import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.api.scene.SceneBuildingUtil;
import com.exiledradio.ponder.api.scene.Selection;
import com.exiledradio.ponder.script.ScriptValues;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

/**
 * Dev-only showcase: one scene walking through the backport family's blocks. Its schematic is
 * eclipse/ponder/assets/backportshowcase/ponder/showcase.nbt (tools/make_showcase.py).
 */
public class BackportShowcase implements PonderPlugin {

	public static final ResourceLocation CAMPFIRE = new ResourceLocation("villagerbackport", "campfire");

	@Override
	public String getModId() {
		return "backportshowcase";
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
		helper.addStoryBoard(CAMPFIRE, "showcase", BackportShowcase::showcase);
	}

	private static Selection sel(SceneBuildingUtil util, int[]... positions) {
		Selection s = null;
		for (int[] p : positions) {
			Selection one = util.select().position(p[0], p[1], p[2]);
			s = s == null ? one : s.add(one);
		}
		return s;
	}

	public static void showcase(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("showcase", "The Backport Family");
		scene.configureBasePlate(0, 0, 7);
		scene.scaleSceneView(.75f);
		scene.setSceneOffsetY(-1);
		scene.showBasePlate();
		scene.idle(15);

		// Village & Pillage
		BlockPos campfire = util.grid().at(3, 1, 3);
		scene.world().showSection(sel(util, new int[] {3, 1, 3}, new int[] {1, 1, 1}, new int[] {1, 2, 1},
			new int[] {2, 1, 1}), EnumFacing.DOWN);
		scene.idle(15);
		scene.overlay().showText(70).text("Village & Pillage: campfires, barrels, lanterns and grindstones")
			.pointAt(util.vector().topOf(campfire)).placeNearTarget().attachKeyFrame();
		scene.idle(40);
		scene.overlay().showControls(util.vector().topOf(campfire), Pointing.DOWN, 30).rightClick()
			.withItem(new ItemStack(Items.FLINT_AND_STEEL));
		scene.idle(10);
		scene.world().modifyBlock(campfire, s -> {
			try {
				return ScriptValues.withProperty(s, "lit", "true");
			} catch (IllegalArgumentException e) {
				return s;
			}
		}, false);
		scene.idle(40);

		// Buzzy Bees
		scene.world().showSection(util.select().position(5, 1, 1), EnumFacing.DOWN);
		scene.idle(10);
		scene.overlay().showText(55).text("Buzzy Bees: beehives and honey").colored(PonderPalette.OUTPUT)
			.pointAt(util.vector().topOf(5, 1, 1)).placeNearTarget().attachKeyFrame();
		scene.idle(65);

		// Trails & Tales
		scene.world().showSection(util.select().fromTo(4, 1, 4, 6, 4, 6).add(util.select().position(3, 1, 5)),
			EnumFacing.DOWN);
		scene.idle(10);
		scene.overlay().showText(55).text("Trails & Tales: cherry groves and amethyst").colored(PonderPalette.FAST)
			.pointAt(util.vector().centerOf(5, 3, 5)).placeNearTarget().attachKeyFrame();
		scene.idle(65);

		// Nether Update
		scene.world().showSection(sel(util, new int[] {1, 1, 5}, new int[] {1, 1, 4}, new int[] {2, 1, 5},
			new int[] {1, 2, 5}), EnumFacing.DOWN);
		scene.idle(10);
		scene.overlay().showText(55).text("Nether Update: netherite, ancient debris and soul lanterns")
			.colored(PonderPalette.RED).pointAt(util.vector().topOf(2, 1, 5)).placeNearTarget().attachKeyFrame();
		scene.idle(65);

		// Update Aquatic
		scene.world().showSection(util.select().fromTo(6, 1, 2, 6, 1, 3), EnumFacing.WEST);
		scene.idle(10);
		scene.overlay().showText(55).text("Update Aquatic: coral, conduits and blue ice").colored(PonderPalette.BLUE)
			.pointAt(util.vector().blockSurface(util.grid().at(6, 1, 2), EnumFacing.UP)).placeNearTarget()
			.attachKeyFrame();
		scene.idle(65);

		// Wild Update
		scene.world().showSection(util.select().fromTo(0, 1, 2, 0, 1, 3), EnumFacing.EAST);
		scene.idle(10);
		scene.overlay().showText(55).text("Wild Update: mud, mangroves and deepslate").colored(PonderPalette.GREEN)
			.pointAt(util.vector().topOf(0, 1, 3)).placeNearTarget().attachKeyFrame();
		scene.idle(65);

		scene.rotateCameraY(-90);
		scene.idle(25);
		scene.overlay().showOutlineWithText(util.select().fromTo(0, 1, 0, 6, 4, 6), 70).colored(PonderPalette.WHITE)
			.text("All built on Backport Core").independent(0).attachKeyFrame();
		scene.idle(80);
		scene.rotateCameraY(90);
		scene.idle(20);
		scene.markAsFinished();
	}
}
