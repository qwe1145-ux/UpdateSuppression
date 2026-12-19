package com.update.suppression.mixin;

import com.update.suppression.FreezeManager;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
	@Shadow
	@Final
	private PersistentEntitySectionManager<Entity> entityManager;

	@Shadow
	@Final
	private EntityTickList entityTickList;

	@Inject(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At("HEAD"), cancellable = true)
	private void update_suppression$frozenTick(BooleanSupplier haveTime, CallbackInfo ci) {
		if (!FreezeManager.isFrozen()) {
			return;
		}

		ServerLevel self = (ServerLevel) (Object) this;
		self.getChunkSource().tick(haveTime, true);

		this.entityTickList.forEach(entity -> {
			if (!entity.isRemoved() && entity instanceof ServerPlayer) {
				self.guardEntityTick(Entity::tick, entity);
			}
		});

		this.entityManager.tick();
		ci.cancel();
	}

	@Inject(
		method = "updateNeighboursOnBlockSet(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipPostEditUpdates(BlockPos pos, BlockState oldState, CallbackInfo ci) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "updateNeighborsAt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipNeighborUpdates(BlockPos pos, Block block, @Nullable Orientation orientation, CallbackInfo ci) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "updateNeighborsAtExceptFromFacing(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/redstone/Orientation;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipNeighborUpdatesExceptFacing(
		BlockPos pos,
		Block block,
		@Nullable Direction skipDirection,
		@Nullable Orientation orientation,
		CallbackInfo ci
	) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "neighborChanged(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipNeighborChanged(BlockPos pos, Block changedBlock, @Nullable Orientation orientation, CallbackInfo ci) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "neighborChanged(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;Z)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipNeighborChangedWithState(
		BlockState state,
		BlockPos pos,
		Block changedBlock,
		@Nullable Orientation orientation,
		boolean movedByPiston,
		CallbackInfo ci
	) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipGameEvent(
		Holder<GameEvent> gameEvent,
		Vec3 position,
		GameEvent.Context context,
		CallbackInfo ci
	) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}

	@Inject(method = "blockEvent(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;II)V", at = @At("HEAD"), cancellable = true)
	private void update_suppression$skipBlockEvent(BlockPos pos, Block block, int paramA, int paramB, CallbackInfo ci) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/util/random/WeightedList;Lnet/minecraft/core/Holder;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void update_suppression$skipExplosion(
		@Nullable Entity source,
		@Nullable DamageSource damageSource,
		@Nullable ExplosionDamageCalculator damageCalculator,
		double x,
		double y,
		double z,
		float radius,
		boolean fire,
		Level.ExplosionInteraction interactionType,
		ParticleOptions smallExplosionParticles,
		ParticleOptions largeExplosionParticles,
		WeightedList<ExplosionParticleInfo> blockParticles,
		Holder<SoundEvent> explosionSound,
		CallbackInfo ci
	) {
		if (FreezeManager.isFrozen()) {
			ci.cancel();
		}
	}
}
