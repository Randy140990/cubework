package com.insidethecube.land;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The shapes of blocks that sit low. What you aim at moves whole. What you walk on is shared out between the block
 * spaces it ends up in, since the game (and mods that speed it up) only looks for it in the space it's asking about.
 */
public final class SeatShapes {
	private SeatShapes() {}

	/** On while a shape is being worked out, so the shapes it's made from come as the game has them. */
	private static final ThreadLocal<Boolean> PLAIN = ThreadLocal.withInitial(() -> false);

	private record Key(VoxelShape own, int seat, VoxelShape above, int aboveSeat, VoxelShape below, int belowSeat) {
		@Override
		public int hashCode() {
			return ((System.identityHashCode(own) * 31 + seat) * 31 + System.identityHashCode(above) + aboveSeat) * 31 + System.identityHashCode(below) + belowSeat;
		}

		@Override
		public boolean equals(Object o) {
			return o instanceof Key k && own == k.own && above == k.above && below == k.below && seat == k.seat && aboveSeat == k.aboveSeat && belowSeat == k.belowSeat;
		}
	}

	private static final ConcurrentHashMap<Key, VoxelShape> CACHE = new ConcurrentHashMap<>();

	public static boolean plain() {
		return PLAIN.get();
	}

	/** Works out a shape as if everything sat where the game thinks it does. */
	public static VoxelShape plainly(Supplier<VoxelShape> shape) {
		boolean was = PLAIN.get();
		PLAIN.set(true);
		try {
			return shape.get();
		} finally {
			PLAIN.set(was);
		}
	}

	public static VoxelShape plain(BlockState s, BlockGetter level, BlockPos pos) {
		return plainly(() -> s.getShape(level, pos));
	}

	private static VoxelShape plainCollision(BlockState s, BlockGetter level, BlockPos pos, CollisionContext context) {
		return plainly(() -> s.getCollisionShape(level, pos, context));
	}

	/** One of a block's other shapes, moved with it. Null: it isn't moved, carry on. */
	public static VoxelShape moved(BlockGetter level, BlockPos pos, Supplier<VoxelShape> shape) {
		Seats seats = Seats.of(level);
		if (seats == null || !seats.any()) return null;
		int seat = seats.get(pos.getX(), pos.getY(), pos.getZ());
		if (seat == 0 || PLAIN.get()) return null;
		VoxelShape s = plainly(shape);
		return s.isEmpty() ? s : CACHE.computeIfAbsent(new Key(s, seat, null, 99, null, 0), k -> s.move(0, seat / 16.0, 0));
	}

	/** What's solid in a block space: its own block, and whatever reaches in from the ones above and below. Null: nothing moved here. */
	public static VoxelShape solid(BlockState s, BlockGetter level, BlockPos pos, CollisionContext context) {
		Seats seats = Seats.of(level);
		if (seats == null || !seats.any()) return null;
		int x = pos.getX(), y = pos.getY(), z = pos.getZ();
		int seat = seats.get(x, y, z), up = seats.get(x, y + 1, z), down = seats.get(x, y - 1, z);
		if (seat == 0 && up >= 0 && down <= 0 || PLAIN.get()) return null;
		VoxelShape own = plainCollision(s, level, pos, context), above = null, below = null;
		if (up < 0) {
			BlockPos p = new BlockPos(x, y + 1, z);
			above = plainCollision(level.getBlockState(p), level, p, context);
		}
		if (down > 0) {
			BlockPos p = new BlockPos(x, y - 1, z);
			below = plainCollision(level.getBlockState(p), level, p, context);
		}
		if (CACHE.size() > 4096) CACHE.clear();
		return CACHE.computeIfAbsent(new Key(own, seat, above, up, below, down), k -> {
			VoxelShape out = k.seat == 0 ? k.own : in(k.own.move(0, k.seat / 16.0, 0));
			if (k.above != null) out = Shapes.or(out, in(k.above.move(0, 1 + k.aboveSeat / 16.0, 0)));
			if (k.below != null) out = Shapes.or(out, in(k.below.move(0, k.belowSeat / 16.0 - 1, 0)));
			return out;
		});
	}

	/** The part of a shape inside the block space. */
	private static VoxelShape in(VoxelShape s) {
		return s.isEmpty() ? s : Shapes.join(s, Shapes.block(), BooleanOp.AND);
	}
}
