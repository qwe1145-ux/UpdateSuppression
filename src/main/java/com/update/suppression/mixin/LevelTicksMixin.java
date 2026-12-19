package com.update.suppression.mixin;

import com.update.suppression.FreezeManager;
import com.update.suppression.duck.ClearableTicks;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.ticks.ScheduledTick;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelTicks.class)
public abstract class LevelTicksMixin<T> implements ClearableTicks {
	@Shadow
	@Final
	private Long2ObjectMap<LevelChunkTicks<T>> allContainers;

	@Shadow
	@Final
	private Long2LongMap nextTickForContainer;

	@Shadow
	@Final
	private Queue<LevelChunkTicks<T>> containersToTick;

	@Shadow
	@Final
	private Queue<ScheduledTick<T>> toRunThisTick;

	@Shadow
	@Final
	private List<ScheduledTick<T>> alreadyRunThisTick;

	@Shadow
	@Final
	private Set<ScheduledTick<?>> toRunThisTickSet;

	@Inject(method = "schedule(Lnet/minecraft/world/ticks/ScheduledTick;)V", at = @At("HEAD"), cancellable = true)
	private void update_suppression$blockSchedule(ScheduledTick<T> tick, CallbackInfo ci) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}

	@Override
	public void update_suppression$clearTicks() {
		for (LevelChunkTicks<T> container : this.allContainers.values()) {
			((ClearableTicks) container).update_suppression$clearTicks();
		}

		this.nextTickForContainer.clear();
		this.containersToTick.clear();
		this.toRunThisTick.clear();
		this.alreadyRunThisTick.clear();
		this.toRunThisTickSet.clear();
	}
}
