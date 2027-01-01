package com.insidethecube.land.mixin;

import com.insidethecube.land.SeatHolder;
import com.insidethecube.land.Seats;
import com.insidethecube.land.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
abstract class LevelMixin implements SeatHolder {
	@Unique
	private final Seats layoftheland$seats = new Seats((Level) (Object) this);

	@Override
	public Seats layoftheland$seats() {
		return layoftheland$seats;
	}

	/** A tree growing on a layer leaves the layer as it is. */
	@Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
	private void layoftheland$spare(BlockPos pos, BlockState state, int flags, int depth, CallbackInfoReturnable<Boolean> cir) {
		if (Setting.spares((Level) (Object) this, pos)) cir.setReturnValue(false);
	}
}
