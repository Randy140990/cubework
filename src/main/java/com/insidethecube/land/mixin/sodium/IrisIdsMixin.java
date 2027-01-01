package com.insidethecube.land.mixin.sodium;

import com.insidethecube.land.LayerBlock;
import com.insidethecube.land.Layers;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shader packs know the game's blocks by name. A layer is the same stuff as its block: glowstone glows, water-worn stone shines. */
@Mixin(targets = "net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings", remap = false)
abstract class IrisIdsMixin {
	@Inject(method = "setBlockStateIds", at = @At("HEAD"))
	private void layoftheland$layers(Object2IntMap<BlockState> ids, CallbackInfo ci) {
		if (ids == null) return;
		for (LayerBlock layer : Layers.all()) {
			BlockState source = layer.source().defaultBlockState();
			if (!ids.containsKey(source)) continue;
			int id = ids.getInt(source);
			for (BlockState s : layer.getStateDefinition().getPossibleStates()) if (!ids.containsKey(s)) ids.put(s, id);
		}
	}
}
