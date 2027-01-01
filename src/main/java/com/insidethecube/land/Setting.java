package com.insidethecube.land;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Something being set down right now: blocks that go into the world while it lasts take its seat. A hand placing a
 * block (and a door's top, a bed's head, whatever comes with it), or a tree growing (all of it).
 */
public final class Setting implements AutoCloseable {
	private static final ThreadLocal<Setting> CURRENT = new ThreadLocal<>();

	private final Level level;
	/** Where the tree stands, or null when it's a hand's doing. */
	private final BlockPos root;
	private final Setting outer;
	/** What's being placed, once that's known. */
	private Block block;
	private int seat;

	private Setting(Level level, BlockPos root, int seat) {
		this.level = level;
		this.root = root;
		this.seat = seat;
		this.outer = CURRENT.get();
		CURRENT.set(this);
	}

	/** By hand: what and where comes in {@link #chosen}. */
	public static Setting down(Level level) {
		return new Setting(level, null, 0);
	}

	public static Setting tree(Level level, BlockPos root, int seat) {
		return new Setting(level, root.immutable(), seat);
	}

	/** The block about to go in, and its seat. */
	public static void chosen(Level level, Block block, int seat) {
		Setting s = CURRENT.get();
		if (s == null || s.root != null || s.level != level) return;
		s.block = block;
		s.seat = seat;
	}

	static Setting current() {
		return CURRENT.get();
	}

	Level level() {
		return level;
	}

	/** The seat for a block that's just changed, or null when it's nothing to do with this. */
	Integer seat(BlockPos pos, BlockState from, BlockState to) {
		if (to.isAir() || to.liquid() || from.is(to.getBlock())) return null;
		return root != null || block != null && to.is(block) ? seat : null;
	}

	/** A tree turns the block it stands on to dirt. Not when that's the layer it's sitting on. */
	public static boolean spares(Level level, BlockPos pos) {
		Setting s = CURRENT.get();
		return s != null && s.root != null && s.level == level && pos.getY() < s.root.getY() && Cell.read(level, pos) != null;
	}

	@Override
	public void close() {
		if (outer == null) CURRENT.remove();
		else CURRENT.set(outer);
	}
}
