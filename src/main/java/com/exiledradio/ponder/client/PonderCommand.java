package com.exiledradio.ponder.client;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import javax.annotation.Nullable;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.foundation.PonderIndex;
import com.exiledradio.ponder.foundation.ui.PonderIndexScreen;
import com.exiledradio.ponder.foundation.ui.PonderUI;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.template.Template;

/**
 * Client command {@code /ponder}: open the index or an item, reload, export a schematic, write the
 * English lang file of a namespace.
 */
public class PonderCommand extends CommandBase {

	@Override
	public String getName() {
		return "ponder";
	}

	@Override
	public String getUsage(ICommandSender sender) {
		return "/ponder [<item>|reload|export <name> <x1> <y1> <z1> <x2> <y2> <z2>|lang <namespace>]";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 0;
	}

	@Override
	public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
		return true;
	}

	@Override
	public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
		if (args.length == 0) {
			ClientScheduler.openNextTick(new PonderIndexScreen());
			return;
		}
		switch (args[0]) {
			case "reload":
				PonderIndex.reload();
				sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Ponder scenes reloaded."));
				return;
			case "export":
				export(sender, args);
				return;
			case "lang":
				if (args.length < 2)
					throw new WrongUsageException("/ponder lang <namespace>");
				writeLang(sender, args[1]);
				return;
			default:
				Item item = getItemByText(sender, args[0]);
				int meta = args.length > 1 ? parseInt(args[1], 0) : 0;
				ItemStack stack = new ItemStack(item, 1, meta);
				if (!PonderIndex.getSceneAccess().doScenesExistFor(stack))
					throw new CommandException("No Ponder scenes for " + item.getRegistryName());
				ClientScheduler.openNextTick(PonderUI.of(stack));
		}
	}

	private void export(ICommandSender sender, String[] args) throws CommandException {
		if (args.length < 8)
			throw new WrongUsageException("/ponder export <name> <x1> <y1> <z1> <x2> <y2> <z2>");
		String name = args[1];
		BlockPos a = parseBlockPos(sender, args, 2, false);
		BlockPos b = parseBlockPos(sender, args, 5, false);
		BlockPos min = new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
		BlockPos max = new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
		BlockPos size = max.subtract(min).add(1, 1, 1);

		ResourceLocation id = name.contains(":") ? new ResourceLocation(name)
			: new ResourceLocation(Ponder.PACK_NAMESPACE, name);
		File file = PackFolder.schematicFile(id.getNamespace(), id.getPath());

		Minecraft mc = Minecraft.getMinecraft();
		MinecraftServer integrated = mc.getIntegratedServer();
		Runnable save = () -> {
			World world = integrated != null ? integrated.getWorld(mc.player.dimension) : mc.world;
			Template template = new Template();
			template.takeBlocksFromWorld(world, min, size, true, Blocks.STRUCTURE_VOID);
			NBTTagCompound tag = template.writeToNBT(new NBTTagCompound());
			try {
				File parent = file.getParentFile();
				if (!parent.isDirectory() && !parent.mkdirs())
					throw new IOException("could not create " + parent);
				try (OutputStream out = new FileOutputStream(file)) {
					CompressedStreamTools.writeCompressed(tag, out);
				}
				mc.addScheduledTask(() -> sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Saved "
					+ size.getX() + "x" + size.getY() + "x" + size.getZ() + " schematic " + id + " to " + file.getPath()
					+ (integrated == null ? TextFormatting.YELLOW
					+ " (from the client world: tile entity data may be incomplete; export in single player for full data)" : ""))));
			} catch (IOException e) {
				Ponder.LOGGER.error("Could not save schematic {}", file, e);
				mc.addScheduledTask(() -> sender.sendMessage(new TextComponentString(TextFormatting.RED
					+ "Could not save " + file.getPath() + ": " + e.getMessage())));
			}
		};
		if (integrated != null && integrated.getWorld(mc.player.dimension) instanceof WorldServer)
			integrated.addScheduledTask(save);
		else
			save.run();
	}

	private void writeLang(ICommandSender sender, String namespace) throws CommandException {
		File file = new File(PackFolder.root(), "generated/" + namespace + "/en_us.lang");
		File parent = file.getParentFile();
		if (!parent.isDirectory() && !parent.mkdirs())
			throw new CommandException("Could not create " + parent);
		int[] count = {0};
		try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8.name())) {
			out.println("# English text of every Ponder scene and tag in \"" + namespace + "\".");
			out.println("# Copy into ponder/assets/" + namespace + "/lang/<language>.lang and translate.");
			PonderIndex.getLangAccess().provideLang(namespace, (k, v) -> {
				out.println(k + "=" + v.replace("\n", "\\n"));
				count[0]++;
			});
		} catch (IOException e) {
			throw new CommandException("Could not write " + file + ": " + e.getMessage());
		}
		sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Wrote " + count[0] + " entries to "
			+ file.getPath()));
	}

	@Override
	public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
		@Nullable BlockPos targetPos) {
		if (args.length == 1) {
			List<String> options = new ArrayList<>(Arrays.asList("reload", "export", "lang"));
			Set<String> items = new TreeSet<>();
			for (ItemStack s : PonderIndex.getSceneAccess().getIndexedItems())
				items.add(String.valueOf(s.getItem().getRegistryName()));
			options.addAll(items);
			return getListOfStringsMatchingLastWord(args, options);
		}
		if (args.length >= 3 && args.length <= 8 && args[0].equals("export"))
			return getTabCompletionCoordinate(args, args.length <= 5 ? 2 : 5, targetPos);
		if (args.length == 2 && args[0].equals("lang")) {
			Set<String> namespaces = new TreeSet<>();
			PonderIndex.forEachPlugin(p -> namespaces.add(p.getModId()));
			namespaces.add(Ponder.PACK_NAMESPACE);
			return getListOfStringsMatchingLastWord(args, namespaces);
		}
		return Collections.emptyList();
	}
}
