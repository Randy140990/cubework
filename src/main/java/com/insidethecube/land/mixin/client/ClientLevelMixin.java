package com.insidethecube.land.mixin.client;

import com.insidethecube.land.Lift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** A torch's flame is at the torch. */
@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
	@WrapOperation(method = "doAnimateTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/Block;animateTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
	private void layoftheland$lift(Block block, BlockState state, Level level, BlockPos pos, RandomSource random, Operation<Void> original) {
		Lift.from(level, pos);
		try {
			original.call(block, state, level, pos, random);
		} finally {
			Lift.done(level);
		}
	}

	@ModifyVariable(method = "doAddParticle", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private double layoftheland$lifted(double y) {
		return y + Lift.by;
	}
}
