package com.insidethecube.land.mixin.sodium;

import com.insidethecube.land.client.Drawn;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.Minecraft;

/** Blocks drawn into chunks, with Sodium (and Iris). */
@Mixin(value = BlockRenderer.class, remap = false)
abstract class SodiumBlockRendererMixin {
	@Shadow
	@Final
	private Vector3f posOffset;

	@Inject(method = "renderModel", at = @At(value = "INVOKE",
			target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer;prepareCulling(Z)V"))
	private void layoftheland$lower(BlockStateModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
		if (Minecraft.getInstance().level != null) posOffset.add(0, Drawn.lift(Minecraft.getInstance().level, pos), 0);
	}
}
