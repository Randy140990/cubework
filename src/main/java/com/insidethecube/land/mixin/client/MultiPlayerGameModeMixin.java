package com.insidethecube.land.mixin.client;

import com.insidethecube.land.Breaking;
import com.insidethecube.land.Sounds;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
	@Shadow
	private GameType localPlayerMode;

	@Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
	private void layoftheland$part(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		Level level = Minecraft.getInstance().level;
		Player player = Minecraft.getInstance().player;
		if (level == null || player == null || !Breaking.partial(level, pos, player)) return;
		if (player.blockActionRestricted(level, pos, localPlayerMode) || !player.getMainHandItem().canDestroyBlock(level.getBlockState(pos), level, pos, player)) return;
		cir.setReturnValue(Breaking.part(level, pos, player));
	}

	@WrapOperation(method = "continueDestroyBlock", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
	private SoundType layoftheland$material(BlockState state, Operation<SoundType> original, @Local(argsOnly = true) BlockPos pos) {
		return Sounds.at(Minecraft.getInstance().level, pos, state, original.call(state));
	}
}
