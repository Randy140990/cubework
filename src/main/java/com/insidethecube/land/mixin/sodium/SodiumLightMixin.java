package com.insidethecube.land.mixin.sodium;

import com.insidethecube.land.Seats;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.caffeinemc.mods.sodium.client.model.light.data.LightDataAccess;
import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The space a lowered block has left is lit by the open air it's now part of. */
@Mixin(value = LightDataAccess.class, remap = false)
abstract class SodiumLightMixin {
	@Shadow
	protected BlockAndTintGetter level;

	@WrapMethod(method = "compute")
	private int layoftheland$open(int x, int y, int z, Operation<Integer> original) {
		Seats seats = Seats.of(level);
		int seat = seats == null ? 0 : seats.get(x, y, z);
		return original.call(x, seat < 0 ? y + 1 : seat > 0 ? y - 1 : y, z);
	}
}
