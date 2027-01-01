package com.insidethecube.land.client;

import com.insidethecube.land.Seats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;

/** What the chunk builders (the game's, Fabric's, Sodium's) ask while drawing. */
public final class Drawn {
	private Drawn() {}

	public static float lift(BlockGetter level, BlockPos pos) {
		return Seats.get(level, pos) / 16F;
	}

	/** Two blocks side by side hide each other's faces only if neither has moved past the other. */
	public static boolean apart(BlockGetter level, BlockPos pos, Direction side) {
		Seats s = Seats.of(level);
		if (s == null || !s.any()) return false;
		return s.get(pos.getX(), pos.getY(), pos.getZ()) != s.get(pos.getX() + side.getStepX(), pos.getY() + side.getStepY(), pos.getZ() + side.getStepZ());
	}

	/** Where to take the light of a block space whose block has moved out of most of it: the open side. Null: where it is. */
	public static BlockPos lit(BlockGetter level, BlockPos pos) {
		int seat = Seats.get(level, pos);
		return seat == 0 ? null : seat < 0 ? pos.above() : pos.below();
	}
}
