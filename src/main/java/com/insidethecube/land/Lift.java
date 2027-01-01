package com.insidethecube.land;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** A block's own flames and smoke come from where it sits. Only ever used on the game's main thread, on a client. */
public final class Lift {
	private Lift() {}

	/** How far to move particles made right now. */
	public static double by;

	public static void from(Level level, BlockPos pos) {
		if (level.isClientSide()) by = Seats.get(level, pos) / 16.0;
	}

	public static void done(Level level) {
		if (level.isClientSide()) by = 0;
	}
}
