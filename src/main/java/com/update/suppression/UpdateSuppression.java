package com.update.suppression;

import com.update.suppression.command.FreezeCommands;
import com.update.suppression.network.FreezePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UpdateSuppression implements ModInitializer {
	public static final String MOD_ID = "update_suppression";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(FreezePayload.TYPE, FreezePayload.STREAM_CODEC);

		ServerLifecycleEvents.SERVER_STARTING.register(server -> FreezeManager.reset());
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> FreezeManager.reset());

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (FreezeManager.isFrozen()) {
				FreezeManager.syncTo(handler.player);
			}
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> FreezeCommands.register(dispatcher));

		LOGGER.info("Update Suppression ready: /qwe freezes all world updates, /unqwe resumes.");
	}
}
