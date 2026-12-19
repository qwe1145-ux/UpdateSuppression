package com.update.suppression.mixin;

import com.update.suppression.FreezeManager;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public abstract class LevelMixin {
	@ModifyVariable(
		method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
		at = @At("HEAD"),
		argsOnly = true,
		index = 3
	)
	private int update_suppression$stripUpdateFlags(int updateFlags) {
		if (FreezeManager.isFrozen() && (Object) this instanceof ServerLevel) {
			return (updateFlags & Block.UPDATE_CLIENTS)
				| Block.UPDATE_KNOWN_SHAPE
				| Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS
				| Block.UPDATE_SKIP_ON_PLACE;
		}

		return updateFlags;
	}

	@Inject(method = "updateNeighbourForOutputSignal(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;)V", at = @At("HEAD"), cancellable = true)
	private void update_suppression$skipOutputSignalUpdate(CallbackInfo ci) {
		if (FreezeManager.isSuppressed()) {
			ci.cancel();
		}
	}
}
