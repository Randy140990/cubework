package com.insidethecube.land;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Aiming: a line through the world finds the part of a block that's outside its own block space too. */
public final class Aim {
	private Aim() {}

	/** What a line hits, given what the game says it hits. */
	public static BlockHitResult nearer(BlockGetter level, ClipContext c, BlockHitResult found) {
		Seats seats = Seats.of(level);
		if (seats == null || !seats.any() || SeatShapes.plain()) return found;
		BlockHitResult[] best = {found};
		double[] far = {found == null || found.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : found.getLocation().distanceToSqr(c.getFrom()) + 1e-6};
		BlockGetter.traverseBlocks(c.getFrom(), c.getTo(), c, (ctx, pos) -> {
			if (seats.get(pos.getX(), pos.getY() + 1, pos.getZ()) < 0) test(level, c, pos.above(), seats, best, far);
			if (seats.get(pos.getX(), pos.getY() - 1, pos.getZ()) > 0) test(level, c, pos.below(), seats, best, far);
			return null;
		}, ctx -> null);
		return best[0];
	}

	private static void test(BlockGetter level, ClipContext c, BlockPos pos, Seats seats, BlockHitResult[] best, double[] far) {
		BlockState s = level.getBlockState(pos);
		VoxelShape shape = SeatShapes.plainly(() -> c.getBlockShape(s, level, pos));
		if (shape.isEmpty()) return;
		BlockHitResult hit = shape.move(0, seats.get(pos.getX(), pos.getY(), pos.getZ()) / 16.0, 0).clip(c.getFrom(), c.getTo(), pos);
		if (hit == null) return;
		double d = hit.getLocation().distanceToSqr(c.getFrom());
		if (d < far[0]) {
			far[0] = d;
			best[0] = hit;
		}
	}
}
