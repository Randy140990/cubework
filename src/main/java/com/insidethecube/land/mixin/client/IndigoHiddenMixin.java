package com.insidethecube.land.mixin.client;

import com.insidethecube.land.client.Drawn;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.impl.client.indigo.renderer.render.BlockRenderInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BlockRenderInfo.class, remap = false)
abstract class IndigoHiddenMixin {
	@Shadow
	public BlockAndTintGetter blockView;
	@Shadow
	public BlockPos blockPos;

	@WrapOperation(method = "shouldDrawSide", at = @At(value = "INVOKE", remap = true,
			target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"))
	private boolean layoftheland$apart(BlockState self, BlockState other, Direction side, Operation<Boolean> original) {
		return Drawn.apart(blockView, blockPos, side) || original.call(self, other, side);
	}
}
