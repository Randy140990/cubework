package com.insidethecube.land.mixin;

import com.insidethecube.land.net.Payloads;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin {
	@Shadow
	@Final
	ServerLevel level;

	@Inject(method = "broadcastChangedChunks", at = @At("HEAD"))
	private void layoftheland$seatsFirst(ProfilerFiller profiler, CallbackInfo ci) {
		Payloads.sendNews(level);
	}
}
