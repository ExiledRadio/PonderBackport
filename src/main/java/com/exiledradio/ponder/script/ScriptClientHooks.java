package com.exiledradio.ponder.script;

import com.exiledradio.ponder.Ponder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

/** Client calls kept out of the script classes, which also load on dedicated servers. */
final class ScriptClientHooks {

	private ScriptClientHooks() {
	}

	static void playSound(String id, float volume, float pitch) {
		SoundEvent event = SoundEvent.REGISTRY.getObject(new ResourceLocation(id));
		if (event == null) {
			Ponder.LOGGER.warn("Ponder script: unknown sound {}", id);
			return;
		}
		Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getRecord(event, pitch, volume));
	}
}
