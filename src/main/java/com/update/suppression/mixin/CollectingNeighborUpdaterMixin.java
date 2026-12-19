package com.update.suppression.mixin;

import com.update.suppression.FreezeManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CollectingNeighborUpdater.class)
public abstract class CollectingNeighborUpdaterMixin {
	@Inject(
		method = "shapeUpdate(Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;II)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipShapeUpdate(
		Direction direction,
		BlockState neighborState,
		BlockPos pos,
		BlockPos neighborPos,
		int updateFlags,
		int updateLimit,
		CallbackInfo ci
	) {
		if (FreezeManager.isSuppressed()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "neighborChanged(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipSimpleNeighborUpdate(
		BlockPos pos,
		Block changedBlock,
		@Nullable Orientation orientation,
		CallbackInfo ci
	) {
		if (FreezeManager.isSuppressed()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "neighborChanged(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;Z)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipFullNeighborUpdate(
		BlockState state,
		BlockPos pos,
		Block changedBlock,
		@Nullable Orientation orientation,
		boolean movedByPiston,
		CallbackInfo ci
	) {
		if (FreezeManager.isSuppressed()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "updateNeighborsAtExceptFromFacing(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/redstone/Orientation;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipMultiNeighborUpdate(
		BlockPos pos,
		Block block,
		@Nullable Direction skipDirection,
		@Nullable Orientation orientation,
		CallbackInfo ci
	) {
		if (FreezeManager.isSuppressed()) {
			ci.cancel();
		}
	}
}
