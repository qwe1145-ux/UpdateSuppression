package com.update.suppression.mixin;

import com.update.suppression.FreezeManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.server.level.ServerChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerChunkCache.class)
public abstract class ServerChunkCacheMixin {
	@Inject(method = "tickChunks(Lnet/minecraft/util/profiling/ProfilerFiller;J)V", at = @At("HEAD"), cancellable = true)
	private void update_suppression$skipWorldSimulation(ProfilerFiller profiler, long timeDiff, CallbackInfo ci) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}
}
