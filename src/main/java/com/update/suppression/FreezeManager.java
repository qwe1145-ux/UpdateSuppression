package com.update.suppression;

import com.update.suppression.duck.ClearableTicks;
import com.update.suppression.network.FreezePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class FreezeManager {
	private static final BoundingBox WORLD_BOUNDS =
		new BoundingBox(-30_000_000, -30_000_000, -30_000_000, 30_000_000, 30_000_000, 30_000_000);

	private static volatile boolean frozen;
	private static volatile boolean clientFrozen;

	private FreezeManager() {
	}

	public static boolean isFrozen() {
		return frozen;
	}

	public static boolean isSuppressed() {
		return frozen || clientFrozen;
	}

	public static boolean freeze(MinecraftServer server) {
		if (frozen) {
			return false;
		}

		frozen = true;
		clearPendingWork(server);
		broadcastState(server, true);
		return true;
	}

	public static boolean unfreeze(MinecraftServer server) {
		if (!frozen) {
			return false;
		}

		clearPendingWork(server);
		frozen = false;
		broadcastState(server, false);
		return true;
	}

	public static void setClientFrozen(boolean value) {
		clientFrozen = value;
	}

	public static void resetClient() {
		clientFrozen = false;
	}

	public static void reset() {
		frozen = false;
		clientFrozen = false;
	}

	public static void syncTo(ServerPlayer player) {
		ServerPlayNetworking.send(player, FreezePayload.of(frozen));
	}

	private static void broadcastState(MinecraftServer server, boolean value) {
		FreezePayload payload = FreezePayload.of(value);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	private static void clearPendingWork(MinecraftServer server) {
		for (ServerLevel level : server.getAllLevels()) {
			((ClearableTicks) level.getBlockTicks()).update_suppression$clearTicks();
			((ClearableTicks) level.getFluidTicks()).update_suppression$clearTicks();
			level.clearBlockEvents(WORLD_BOUNDS);
		}
	}
}
