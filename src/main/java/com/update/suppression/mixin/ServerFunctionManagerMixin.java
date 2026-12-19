package com.update.suppression.mixin;

import com.update.suppression.FreezeManager;
import net.minecraft.server.ServerFunctionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerFunctionManager.class)
public abstract class ServerFunctionManagerMixin {
	@Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
	private void update_suppression$freezeTickFunctions(CallbackInfo ci) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}
}
