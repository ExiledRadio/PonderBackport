package com.exiledradio.ponder.script;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.registration.PonderPlugin;
import com.exiledradio.ponder.api.registration.PonderSceneRegistrationHelper;
import com.exiledradio.ponder.api.registration.PonderTagRegistrationHelper;
import com.exiledradio.ponder.api.registration.TagBuilder;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.PonderStoryBoardEntry;

import net.minecraft.util.ResourceLocation;

/** Registers what scripts declared. Runs after every mod plugin, so removals see their scenes. */
public class ScriptPlugin implements PonderPlugin {

	@Override
	public String getModId() {
		return Ponder.PACK_NAMESPACE;
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
		for (ResourceLocation removed : ScriptPonder.REMOVED)
			PonderIndex.getSceneAccess().removeAll(removed);
		for (ScriptPonder.SceneDecl decl : ScriptPonder.SCENES) {
			PonderStoryBoardEntry entry = new PonderStoryBoardEntry(decl.toStoryBoard(), decl.id.getNamespace(),
				decl.schematic, decl.stack.getItem().getRegistryName());
			entry.highlightTags(decl.tags.toArray(new ResourceLocation[0]));
			if (decl.stack.getHasSubtypes())
				entry.forMetadata(decl.stack.getMetadata());
			PonderIndex.getSceneAccess().addStoryBoard(entry);
		}
	}

	@Override
	public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
		for (ScriptPonder.TagDecl tag : ScriptPonder.TAGS) {
			TagBuilder builder = helper.registerTag(tag.id).title(tag.title).description(tag.description);
			if (!tag.icon.isEmpty())
				builder.item(tag.icon, true, true);
			if (tag.index)
				builder.addToIndex();
			builder.register();
			for (net.minecraft.item.ItemStack stack : tag.items)
				helper.addTagToComponent(stack.getItem().getRegistryName(), tag.id);
		}
		for (ResourceLocation[] add : ScriptPonder.TAG_ADDITIONS)
			helper.addTagToComponent(add[1], add[0]);
	}
}
