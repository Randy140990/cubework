package com.insidethecube.land.mixin;

import com.insidethecube.land.Seats;
import com.insidethecube.land.Setting;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;

/** A tree grown from a sapling that sits low sits low itself, all of it. */
@Mixin(TreeGrower.class)
abstract class TreeGrowerMixin {
	@WrapMethod(method = "growTree")
	private boolean layoftheland$grow(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState sapling, RandomSource random, Operation<Boolean> original) {
		int seat = Seats.get(level, pos);
		if (seat == 0) return original.call(level, generator, pos, sapling, random);
		try (Setting s = Setting.tree(level, pos, seat)) {
			return original.call(level, generator, pos, sapling, random);
		}
	}
}
