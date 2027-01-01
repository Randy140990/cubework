package com.insidethecube.land.mixin.client;

import com.insidethecube.land.client.Drawn;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.impl.client.indigo.renderer.render.TerrainRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Blocks drawn into chunks, without Sodium. */
@Mixin(value = TerrainRenderContext.class, remap = false)
abstract class IndigoRenderMixin {
	@WrapOperation(method = "bufferModel", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V", remap = true))
	private void layoftheland$lower(PoseStack pose, double x, double y, double z, Operation<Void> original, @Local(argsOnly = true) BlockPos pos) {
		original.call(pose, x, Minecraft.getInstance().level == null ? y : y + Drawn.lift(Minecraft.getInstance().level, pos), z);
	}
}
