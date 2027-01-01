package com.insidethecube.land.mixin;

import com.insidethecube.land.Aim;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockGetter.class)
interface BlockGetterMixin {
	@Inject(method = "clip", at = @At("RETURN"), cancellable = true)
	private void layoftheland$aim(ClipContext context, CallbackInfoReturnable<BlockHitResult> cir) {
		BlockHitResult found = cir.getReturnValue(), nearer = Aim.nearer((BlockGetter) this, context, found);
		if (nearer != found) cir.setReturnValue(nearer);
	}
}
