package com.insidethecube.land;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirtPathBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

/** How high a block's flat top is, and how low its flat underside: what something set down on it, or hung from it, meets. */
public final class Surfaces {
	private Surfaces() {}

	/** Set while the game asks whether something can stay where it is: a flat top of any height will hold it up. */
	private static final ThreadLocal<Boolean> ASKING = ThreadLocal.withInitial(() -> false);

	public static boolean asking() {
		return ASKING.get();
	}

	public static boolean ask(boolean on) {
		boolean was = ASKING.get();
		ASKING.set(on);
		return was;
	}

	/** The height of the flat top, in pixels: 16 unless the block has a whole, level top somewhere lower. */
	public static int top(BlockGetter level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		if (s.isAir()) return 16;
		if (s.getBlock() instanceof LayerBlock) return s.getValue(LayerBlock.LAYERS) * 2;
		if (s.getBlock() instanceof SnowLayerBlock) return s.getValue(SnowLayerBlock.LAYERS) * 2;
		if (s.getBlock() instanceof SharedBlock) {
			int top = 0;
			for (Piece p : SharedEntity.pieces(level, pos)) top = Math.max(top, p.to());
			return top == 0 ? 16 : top * 2;
		}
		// (A path and ploughed earth are a pixel low, and the game's own things already allow for it.)
		if (s.getBlock() instanceof DirtPathBlock || s.getBlock() instanceof FarmBlock) return 16;
		AABB b = flat(s, level, pos);
		if (b == null) return 16;
		int top = (int) Math.round(b.maxY * 16);
		return b.minY <= 0 && top > 0 && top < 16 ? top : 16;
	}

	/** The height of the flat underside, in pixels: 0 unless it's a whole, level one somewhere higher (a top slab's is 8). */
	public static int bottom(BlockGetter level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		if (s.isAir()) return 0;
		if (s.getBlock() instanceof SharedBlock) {
			int bottom = 8;
			for (Piece p : SharedEntity.pieces(level, pos)) bottom = Math.min(bottom, p.from());
			return bottom == 8 ? 0 : bottom * 2;
		}
		AABB b = flat(s, level, pos);
		if (b == null) return 0;
		int bottom = (int) Math.round(b.minY * 16);
		return b.maxY >= 1 && bottom > 0 && bottom < 16 ? bottom : 0;
	}

	/** A block that's one box as wide as the space, or null. */
	private static AABB flat(BlockState s, BlockGetter level, BlockPos pos) {
		VoxelShape shape = SeatShapes.plain(s, level, pos);
		if (shape.isEmpty()) return null;
		AABB b = shape.bounds();
		if (b.minX > 0 || b.minZ > 0 || b.maxX < 1 || b.maxZ < 1) return null;
		return shape.toAabbs().size() == 1 ? b : null;
	}

	/** The seat of something standing on the block here. */
	public static int seatOn(BlockGetter level, BlockPos floor) {
		return top(level, floor) - 16 + Seats.get(level, floor);
	}

	/** The seat of something hanging from the block here. */
	public static int seatUnder(BlockGetter level, BlockPos ceiling) {
		return bottom(level, ceiling) + Seats.get(level, ceiling);
	}

	/** True when a flat but low top (or high underside) should hold something up, though the game would say no. */
	public static boolean holds(BlockState s, BlockGetter level, BlockPos pos, Direction side) {
		return side == Direction.UP ? top(level, pos) < 16 : side == Direction.DOWN && bottom(level, pos) > 0;
	}

	/** After a surface moves: what stood on it, and what stands on that, moves with it. */
	static void settle(Level level, BlockPos floor, int before) {
		Seats seats = Seats.at(level);
		if (!seats.any()) return;
		BlockPos.MutableBlockPos at = floor.mutable().move(0, 1, 0);
		int old = seats.get(at.getX(), at.getY(), at.getZ());
		int base = Seats.get(level, floor);
		if (old == 0 || old != before - 16 + base || level.getBlockState(floor).isAir()) return;
		int now = top(level, floor) - 16 + base;
		if (now == old || now > 15 || now < -15) return;
		for (int i = 0; i < level.getHeight() && seats.get(at.getX(), at.getY(), at.getZ()) == old && !level.getBlockState(at).isAir(); i++) {
			seats.set(at.immutable(), now);
			at.move(0, 1, 0);
		}
	}
}
