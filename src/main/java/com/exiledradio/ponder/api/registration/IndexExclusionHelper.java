package com.exiledradio.ponder.api.registration;

import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

/** Keeps items out of the Ponder index; their scenes still open from tooltips. */
public interface IndexExclusionHelper {

	IndexExclusionHelper exclude(Item item);

	IndexExclusionHelper exclude(Block block);

	IndexExclusionHelper excludeItemVariants(Class<? extends Item> itemClazz, Item originalVariant);

	IndexExclusionHelper excludeBlockVariants(Class<? extends Block> blockClazz, Block originalVariant);

	IndexExclusionHelper exclude(Predicate<Item> predicate);
}
