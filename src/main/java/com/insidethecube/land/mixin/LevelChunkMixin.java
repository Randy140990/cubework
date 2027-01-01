package com.insidethecube.land.mixin;

import com.insidethecube.land.SeatHolder;
import com.insidethecube.land.Seats;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelChunk.class)
abstract class LevelChunkMixin implements SeatHolder {
	@Shadow
	@Final
	Level level;

	@Override
	public Seats layoftheland$seats() {
		return level == null ? null : Seats.at(level);
	}

	/** Every block change comes through here, whoever makes it. */
	@WrapOperation(method = "setBlockState", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState layoftheland$changed(LevelChunkSection section, int x, int y, int z, BlockState state, Operation<BlockState> original, BlockPos pos) {
		BlockState was = original.call(section, x, y, z, state);
		if (was != state) Seats.at(level).changed(pos, was, state);
		return was;
	}
}
