package com.exiledradio.ponder.client;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import com.exiledradio.ponder.Ponder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.FolderResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/**
 * {@code <game>/ponder/} is a resource pack that is always on: pack makers put schematics in
 * {@code ponder/assets/<ns>/ponder/} and text in {@code ponder/assets/<ns>/lang/}, like kubejs/assets.
 */
public final class PackFolder {

	private PackFolder() {
	}

	public static File root() {
		return new File(Minecraft.getMinecraft().gameDir, "ponder");
	}

	public static File schematicFile(String namespace, String path) {
		return new File(root(), "assets/" + namespace + "/ponder/" + path + ".nbt");
	}

	public static void addEarly() {
		try {
			File root = root();
			File assets = new File(root, "assets/" + Ponder.PACK_NAMESPACE + "/ponder");
			if (!assets.isDirectory() && !assets.mkdirs())
				Ponder.LOGGER.warn("Could not create {}", assets);
			File meta = new File(root, "pack.mcmeta");
			if (!meta.exists())
				Files.write(meta.toPath(), ("{\n  \"pack\": {\n    \"pack_format\": 3,\n"
					+ "    \"description\": \"Ponder scenes and text added by this modpack\"\n  }\n}\n")
					.getBytes(StandardCharsets.UTF_8));
			File readme = new File(root, "README.txt");
			if (!readme.exists())
				Files.write(readme.toPath(), ("Ponder Backport pack folder. Everything here is loaded as a resource pack.\n\n"
					+ "Schematics: assets/<namespace>/ponder/<path>.nbt (vanilla structure-block format).\n"
					+ "  Save one with: /ponder export <name> <x1> <y1> <z1> <x2> <y2> <z2>\n"
					+ "Text:       assets/<namespace>/lang/en_us.lang\n"
					+ "  Write the English text of every scene with: /ponder lang <namespace>\n\n"
					+ "Scripts use the namespace \"" + Ponder.PACK_NAMESPACE + "\" when none is given.\n")
					.getBytes(StandardCharsets.UTF_8));
			List<IResourcePack> packs = ReflectionHelper.getPrivateValue(Minecraft.class, Minecraft.getMinecraft(),
				"defaultResourcePacks", "field_110449_ao");
			packs.add(new FolderResourcePack(root));
		} catch (IOException | RuntimeException e) {
			Ponder.LOGGER.error("Could not add the Ponder pack folder", e);
		}
	}
}
