package com.update.suppression.mixin;

import com.update.suppression.FreezeManager;
import com.update.suppression.duck.ClearableTicks;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.SavedTick;
import net.minecraft.world.ticks.ScheduledTick;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunkTicks.class)
public abstract class LevelChunkTicksMixin<T> implements ClearableTicks {
	@Shadow
	@Final
	private Queue<ScheduledTick<T>> tickQueue;

	@Shadow
	@Final
	private Set<ScheduledTick<?>> ticksPerPosition;

	@Shadow
	private List<SavedTick<T>> pendingTicks;

	@Inject(method = "unpack(J)V", at = @At("HEAD"), cancellable = true)
	private void update_suppression$deferUnpack(long currentTick, CallbackInfo ci) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}

	@Override
	public void update_suppression$clearTicks() {
		this.tickQueue.clear();
		this.ticksPerPosition.clear();
		this.pendingTicks = null;
	}
}
