package com.insidethecube.land;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/** What a shared block space sounds like: the thing on top of it. */
public final class Sounds {
	private Sounds() {}

	public static SoundType at(Level level, BlockPos pos, BlockState state, SoundType otherwise) {
		if (!(state.getBlock() instanceof SharedBlock) || level == null) return otherwise;
		var pieces = SharedEntity.pieces(level, pos);
		return pieces.isEmpty() ? otherwise : pieces.getLast().look().getSoundType();
	}
}
