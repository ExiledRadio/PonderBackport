package com.exiledradio.ponder.foundation.content;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.PonderPalette;
import com.exiledradio.ponder.api.Pointing;
import com.exiledradio.ponder.api.element.ElementLink;
import com.exiledradio.ponder.api.element.WorldSectionElement;
import com.exiledradio.ponder.api.registration.PonderPlugin;
import com.exiledradio.ponder.api.registration.PonderSceneRegistrationHelper;
import com.exiledradio.ponder.api.registration.PonderTagRegistrationHelper;
import com.exiledradio.ponder.api.scene.SceneBuilder;
import com.exiledradio.ponder.api.scene.SceneBuildingUtil;
import com.exiledradio.ponder.api.scene.Selection;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLever;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Example scenes for vanilla blocks, written the way a mod would write its own. */
public class ExampleScenes implements PonderPlugin {

	public static final ResourceLocation REDSTONE = new ResourceLocation(Ponder.MOD_ID, "redstone");

	@Override
	public String getModId() {
		return Ponder.MOD_ID;
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
		PonderSceneRegistrationHelper<Block> blocks = helper.withKeyFunction(Block::getRegistryName);
		blocks.forComponents(Blocks.PISTON, Blocks.STICKY_PISTON)
			.addStoryBoard("example/piston", ExampleScenes::piston, REDSTONE);
		blocks.forComponents(Blocks.LEVER)
			.addStoryBoard("example/lever", ExampleScenes::lever, REDSTONE);
	}

	@Override
	public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
		helper.registerTag(REDSTONE).item(Items.REDSTONE).title("Redstone")
			.description("Blocks that send, carry or react to redstone signals").addToIndex().register();
		PonderTagRegistrationHelper<Block> blocks = helper.withKeyFunction(Block::getRegistryName);
		blocks.addToTag(REDSTONE).add(Blocks.PISTON).add(Blocks.STICKY_PISTON).add(Blocks.LEVER)
			.add(Blocks.REDSTONE_LAMP);
	}

	/**
	 * Schematic: 5x5 stone plate; piston at (1,1,2) facing east, cobblestone at (3,1,2). The block is
	 * shown one space back, in front of the piston, and slides to where it really is when pushed.
	 */
	public static void piston(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("piston", "Pushing blocks with Pistons");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();
		scene.idle(10);

		BlockPos piston = util.grid().at(1, 1, 2);
		BlockPos head = util.grid().at(2, 1, 2);
		BlockPos pushed = util.grid().at(3, 1, 2);
		BlockPos power = util.grid().at(0, 1, 2);

		scene.world().showSection(util.select().position(piston), EnumFacing.DOWN);
		scene.idle(10);
		scene.overlay().showText(60).text("Pistons push the block in front of them when powered")
			.pointAt(util.vector().topOf(piston)).placeNearTarget().attachKeyFrame();
		scene.idle(70);

		ElementLink<WorldSectionElement> block = scene.world().showIndependentSection(util.select().position(pushed),
			EnumFacing.DOWN);
		scene.world().moveSection(block, new Vec3d(-1, 0, 0), 0);
		scene.idle(20);

		scene.world().setBlock(power, Blocks.REDSTONE_BLOCK.getDefaultState(), false);
		scene.world().showSection(util.select().position(power), EnumFacing.DOWN);
		scene.idle(15);
		scene.effects().indicateRedstone(power);
		scene.world().modifyBlock(piston, s -> s.withProperty(net.minecraft.block.BlockPistonBase.EXTENDED, true), false);
		scene.world().setBlock(head, Blocks.PISTON_HEAD.getDefaultState()
			.withProperty(net.minecraft.block.BlockPistonExtension.FACING, EnumFacing.EAST), false);
		// The head starts inside the piston and slides out with the block, as a real piston animates.
		ElementLink<WorldSectionElement> arm = scene.world().showIndependentSectionImmediately(
			util.select().position(head));
		scene.world().moveSection(arm, new Vec3d(-1, 0, 0), 0);
		scene.world().moveSection(arm, new Vec3d(1, 0, 0), 3);
		scene.world().moveSection(block, new Vec3d(1, 0, 0), 3);
		scene.overlay().showText(60).text("A redstone signal extends the piston").colored(PonderPalette.RED)
			.pointAt(util.vector().topOf(power)).placeNearTarget().attachKeyFrame();
		scene.idle(70);

		scene.rotateCameraY(90);
		scene.idle(20);
		scene.overlay().showOutlineWithText(util.select().position(pushed), 60).colored(PonderPalette.GREEN)
			.text("The pushed block moves one space").placeNearTarget();
		scene.idle(70);
		scene.rotateCameraY(-90);
		scene.idle(20);
		scene.markAsFinished();
	}

	/** Schematic: 5x5 stone plate; lever on top of stone at (2,1,2) with lamp at (3,1,2). */
	public static void lever(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("lever", "Using Levers");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();
		scene.idle(10);

		BlockPos lever = util.grid().at(1, 1, 2);
		BlockPos lamp = util.grid().at(2, 1, 2);
		Selection all = util.select().fromTo(1, 1, 2, 2, 1, 2);

		scene.world().showSection(all, EnumFacing.DOWN);
		scene.idle(15);
		scene.overlay().showControls(util.vector().topOf(lever), Pointing.DOWN, 40).rightClick();
		scene.idle(7);
		scene.world().modifyBlock(lever, s -> s.cycleProperty(BlockLever.POWERED), false);
		scene.world().toggleRedstonePower(util.select().position(lamp));
		scene.effects().indicateRedstone(lever);
		scene.overlay().showText(60).text("Right-click a lever to turn its signal on and off")
			.pointAt(util.vector().blockSurface(lever, EnumFacing.WEST)).placeNearTarget().attachKeyFrame();
		scene.idle(70);

		scene.overlay().showControls(util.vector().topOf(lever), Pointing.DOWN, 40).rightClick()
			.withItem(new ItemStack(Items.REDSTONE));
		scene.idle(7);
		scene.world().modifyBlock(lever, s -> s.cycleProperty(BlockLever.POWERED), false);
		scene.world().toggleRedstonePower(util.select().position(lamp));
		scene.idle(40);
		scene.markAsFinished();
	}
}
