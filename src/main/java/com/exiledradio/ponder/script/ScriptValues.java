package com.exiledradio.ponder.script;

import java.util.List;
import java.util.Locale;

import com.exiledradio.ponder.Ponder;
import com.exiledradio.ponder.api.PonderPalette;
import com.exiledradio.ponder.api.Pointing;
import com.exiledradio.ponder.api.scene.SceneBuildingUtil;
import com.exiledradio.ponder.api.scene.Selection;

import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Turns what scripts pass into game values, the way PonderJS accepts [x, y, z] arrays and strings:
 * positions, vectors, selections, facings, block states, item stacks and colors.
 */
public final class ScriptValues {

	private ScriptValues() {
	}

	public static double[] numbers(Object o) {
		if (o instanceof double[])
			return (double[]) o;
		if (o instanceof int[]) {
			int[] a = (int[]) o;
			double[] r = new double[a.length];
			for (int i = 0; i < a.length; i++)
				r[i] = a[i];
			return r;
		}
		if (o instanceof float[]) {
			float[] a = (float[]) o;
			double[] r = new double[a.length];
			for (int i = 0; i < a.length; i++)
				r[i] = a[i];
			return r;
		}
		if (o instanceof Object[]) {
			Object[] a = (Object[]) o;
			double[] r = new double[a.length];
			for (int i = 0; i < a.length; i++)
				r[i] = ((Number) a[i]).doubleValue();
			return r;
		}
		if (o instanceof List) {
			List<?> l = (List<?>) o;
			double[] r = new double[l.size()];
			for (int i = 0; i < l.size(); i++)
				r[i] = ((Number) l.get(i)).doubleValue();
			return r;
		}
		throw new IllegalArgumentException("Expected numbers like [x, y, z], got " + describe(o));
	}

	public static BlockPos pos(Object o) {
		if (o instanceof BlockPos)
			return (BlockPos) o;
		if (o instanceof Vec3d)
			return new BlockPos((Vec3d) o);
		double[] n = numbers(o);
		if (n.length != 3)
			throw new IllegalArgumentException("A position needs 3 numbers, got " + n.length);
		return new BlockPos(Math.floor(n[0]), Math.floor(n[1]), Math.floor(n[2]));
	}

	/** Vectors: [x, y, z] numbers or a Vec3d; a BlockPos means its center. */
	public static Vec3d vec(Object o) {
		if (o instanceof Vec3d)
			return (Vec3d) o;
		if (o instanceof BlockPos) {
			BlockPos p = (BlockPos) o;
			return new Vec3d(p.getX() + .5, p.getY() + .5, p.getZ() + .5);
		}
		double[] n = numbers(o);
		if (n.length != 3)
			throw new IllegalArgumentException("A vector needs 3 numbers, got " + n.length);
		return new Vec3d(n[0], n[1], n[2]);
	}

	/** Selections: a Selection, a position, [x, y, z], or [x1, y1, z1, x2, y2, z2]. */
	public static Selection selection(Object o, SceneBuildingUtil util) {
		if (o instanceof Selection)
			return (Selection) o;
		if (o instanceof BlockPos)
			return util.select().position((BlockPos) o);
		double[] n = numbers(o);
		if (n.length == 3)
			return util.select().position((int) n[0], (int) n[1], (int) n[2]);
		if (n.length == 6)
			return util.select().fromTo((int) n[0], (int) n[1], (int) n[2], (int) n[3], (int) n[4], (int) n[5]);
		throw new IllegalArgumentException("A selection needs 3 or 6 numbers, got " + n.length);
	}

	public static AxisAlignedBB box(Object o) {
		if (o instanceof AxisAlignedBB)
			return (AxisAlignedBB) o;
		double[] n = numbers(o);
		if (n.length != 6)
			throw new IllegalArgumentException("A box needs 6 numbers, got " + n.length);
		return new AxisAlignedBB(n[0], n[1], n[2], n[3], n[4], n[5]);
	}

	/** Facings: an EnumFacing or a name ("down", "north"...). Null stays null (no fade direction). */
	public static EnumFacing facing(Object o) {
		if (o == null || o instanceof EnumFacing)
			return (EnumFacing) o;
		EnumFacing f = EnumFacing.byName(o.toString().toLowerCase(Locale.ROOT));
		if (f == null)
			throw new IllegalArgumentException("Unknown direction " + o + "; use down, up, north, south, west or east");
		return f;
	}

	public static Pointing pointing(Object o) {
		if (o instanceof Pointing)
			return (Pointing) o;
		return Pointing.valueOf(o.toString().toUpperCase(Locale.ROOT));
	}

	public static PonderPalette palette(Object o) {
		if (o instanceof PonderPalette)
			return (PonderPalette) o;
		return PonderPalette.valueOf(o.toString().toUpperCase(Locale.ROOT));
	}

	/** Block states: an IBlockState, a Block, or "modid:block[prop=value,...]". */
	public static IBlockState state(Object o) {
		if (o instanceof IBlockState)
			return (IBlockState) o;
		if (o instanceof Block)
			return ((Block) o).getDefaultState();
		String s = o.toString().trim();
		String name = s;
		String props = null;
		int bracket = s.indexOf('[');
		if (bracket >= 0 && s.endsWith("]")) {
			name = s.substring(0, bracket);
			props = s.substring(bracket + 1, s.length() - 1);
		}
		Block block = Block.REGISTRY.getObject(new ResourceLocation(name));
		if (block == null || (block.getRegistryName() != null && !block.getRegistryName().equals(new ResourceLocation(name))))
			throw new IllegalArgumentException("Unknown block " + name);
		IBlockState state = block.getDefaultState();
		if (props != null && !props.isEmpty())
			for (String pair : props.split(",")) {
				String[] kv = pair.split("=");
				if (kv.length == 2)
					state = withProperty(state, kv[0].trim(), kv[1].trim());
			}
		return state;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	public static IBlockState withProperty(IBlockState state, String property, String value) {
		for (IProperty p : state.getPropertyKeys()) {
			if (!p.getName().equals(property))
				continue;
			com.google.common.base.Optional parsed = p.parseValue(value);
			if (!parsed.isPresent())
				throw new IllegalArgumentException("Property " + property + " of " + state.getBlock().getRegistryName()
					+ " has no value " + value + "; allowed: " + p.getAllowedValues());
			return state.withProperty(p, (Comparable) parsed.get());
		}
		throw new IllegalArgumentException(state.getBlock().getRegistryName() + " has no property " + property
			+ "; it has " + state.getPropertyKeys());
	}

	@SuppressWarnings("rawtypes")
	public static IProperty property(IBlockState state, String name) {
		for (IProperty p : state.getPropertyKeys())
			if (p.getName().equals(name))
				return p;
		throw new IllegalArgumentException(state.getBlock().getRegistryName() + " has no property " + name);
	}

	/** Item stacks: an ItemStack, Item, Block, or "modid:item" / "modid:item:meta". */
	public static ItemStack stack(Object o) {
		if (o instanceof ItemStack)
			return (ItemStack) o;
		if (o instanceof Item)
			return new ItemStack((Item) o);
		if (o instanceof Block)
			return new ItemStack((Block) o);
		String s = o.toString().trim();
		int meta = 0;
		String[] parts = s.split(":");
		String id = s;
		if (parts.length == 3) {
			id = parts[0] + ":" + parts[1];
			meta = parts[2].equals("*") ? 0 : Integer.parseInt(parts[2]);
		}
		Item item = Item.REGISTRY.getObject(new ResourceLocation(id));
		if (item == null)
			throw new IllegalArgumentException("Unknown item " + id);
		return new ItemStack(item, 1, meta);
	}

	/** Ids: "path" means the modpack namespace. */
	public static ResourceLocation id(Object o) {
		if (o instanceof ResourceLocation)
			return (ResourceLocation) o;
		String s = o.toString();
		return s.contains(":") ? new ResourceLocation(s) : new ResourceLocation(Ponder.PACK_NAMESPACE, s);
	}

	static String describe(Object o) {
		return o == null ? "nothing" : o.getClass().getSimpleName() + " " + o;
	}
}
