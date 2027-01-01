package com.insidethecube.land.mixin;

import com.insidethecube.land.Placing;
import com.insidethecube.land.Setting;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
abstract class BlockItemMixin {
	@WrapMethod(method = "place")
	private InteractionResult layoftheland$place(BlockPlaceContext context, Operation<InteractionResult> original) {
		InteractionResult r = Placing.fill(context, (BlockItem) (Object) this);
		if (r != null) return r;
		try (Setting s = Setting.down(context.getLevel())) {
			return original.call(context);
		}
	}

	@WrapOperation(method = "place", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean layoftheland$seat(BlockItem item, BlockPlaceContext context, BlockState state, Operation<Boolean> original) {
		Setting.chosen(context.getLevel(), state.getBlock(), Placing.seat(context, state));
		return original.call(item, context, state);
	}
}
