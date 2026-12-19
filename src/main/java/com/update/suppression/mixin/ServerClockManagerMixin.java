package com.update.suppression.mixin;

import com.update.suppression.FreezeManager;
import net.minecraft.world.clock.ServerClockManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerClockManager.class)
public abstract class ServerClockManagerMixin {
	@Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
	private void update_suppression$freezeClocks(CallbackInfo ci) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}
}
