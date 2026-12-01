package com.exiledradio.ponder.foundation.registration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.exiledradio.ponder.api.registration.IndexExclusionHelper;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

public class PonderIndexExclusionHelper implements IndexExclusionHelper {

	private final List<Predicate<Item>> exclusions = new ArrayList<>();

	public List<Predicate<Item>> getExclusions() {
		return exclusions;
	}

	@Override
	public IndexExclusionHelper exclude(Item item) {
		exclusions.add(i -> i == item);
		return this;
	}

	@Override
	public IndexExclusionHelper exclude(Block block) {
		Item item = Item.getItemFromBlock(block);
		exclusions.add(i -> i == item);
		return this;
	}

	@Override
	public IndexExclusionHelper excludeItemVariants(Class<? extends Item> itemClazz, Item originalVariant) {
		exclusions.add(i -> itemClazz.isInstance(i) && i != originalVariant);
		return this;
	}

	@Override
	public IndexExclusionHelper excludeBlockVariants(Class<? extends Block> blockClazz, Block originalVariant) {
		exclusions.add(i -> i instanceof ItemBlock && blockClazz.isInstance(((ItemBlock) i).getBlock())
			&& ((ItemBlock) i).getBlock() != originalVariant);
		return this;
	}

	@Override
	public IndexExclusionHelper exclude(Predicate<Item> predicate) {
		exclusions.add(predicate);
		return this;
	}
}
