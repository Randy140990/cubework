package com.insidethecube.land.mixin.sodium;

import com.insidethecube.land.client.Drawn;
import net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractBlockRenderContext.class, remap = false)
abstract class SodiumHiddenMixin {
	@Shadow
	protected BlockAndTintGetter level;
	@Shadow
	protected BlockPos pos;

	@Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
	private void layoftheland$apart(Direction side, CallbackInfoReturnable<Boolean> cir) {
		if (Drawn.apart(level, pos, side)) cir.setReturnValue(true);
	}
}
