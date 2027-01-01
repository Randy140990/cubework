package com.insidethecube.land.mixin;

import com.insidethecube.land.Breaking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
	@Shadow
	protected ServerLevel level;
	@Shadow
	@Final
	protected ServerPlayer player;
	@Shadow
	private GameType gameModeForPlayer;

	@Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
	private void layoftheland$part(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (!Breaking.partial(level, pos, player)) return;
		if (!player.getMainHandItem().canDestroyBlock(level.getBlockState(pos), level, pos, player) || player.blockActionRestricted(level, pos, gameModeForPlayer)) return;
		cir.setReturnValue(Breaking.part(level, pos, player));
	}
}
