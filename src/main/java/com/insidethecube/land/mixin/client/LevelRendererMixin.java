package com.insidethecube.land.mixin.client;

import com.insidethecube.land.client.Drawn;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
	/** Chests, signs, banners and the rest that are drawn apart from the ground. */
	@WrapOperation(method = "submitBlockEntities", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"))
	private void layoftheland$lower(BlockEntityRenderDispatcher dispatcher, BlockEntityRenderState state, PoseStack pose, SubmitNodeCollector to, CameraRenderState camera,
			Operation<Void> original) {
		if (Minecraft.getInstance().level != null) pose.translate(0, Drawn.lift(Minecraft.getInstance().level, state.blockPos), 0);
		original.call(dispatcher, state, pose, to, camera);
	}

	@WrapMethod(method = "getLightColor(Lnet/minecraft/client/renderer/LevelRenderer$BrightnessGetter;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I")
	private static int layoftheland$light(LevelRenderer.BrightnessGetter getter, BlockAndTintGetter level, BlockState state, BlockPos pos, Operation<Integer> original) {
		BlockPos lit = Drawn.lit(level, pos);
		if (lit == null) return original.call(getter, level, state, pos);
		// (A glowing block still glows; the rest of the light is the open side's.)
		int own = original.call(getter, level, state, pos), open = original.call(getter, level, level.getBlockState(lit), lit);
		return Math.max(own & 0xFFFF, open & 0xFFFF) | Math.max(own >>> 16, open >>> 16) << 16;
	}
}
