package com.insidethecube.land.mixin;

import com.insidethecube.land.Sounds;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class FallSoundMixin {
	@WrapOperation(method = "playBlockFallSound", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
	private SoundType layoftheland$material(BlockState state, Operation<SoundType> original) {
		LivingEntity self = (LivingEntity) (Object) this;
		return Sounds.at(self.level(), BlockPos.containing(self.getX(), self.getY() - 0.2, self.getZ()), state, original.call(state));
	}
}
