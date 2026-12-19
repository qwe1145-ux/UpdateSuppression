package com.update.suppression.client;

import com.update.suppression.FreezeManager;
import com.update.suppression.network.FreezePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class UpdateSuppressionClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(FreezePayload.TYPE,
			(payload, context) -> FreezeManager.setClientFrozen(payload.frozen()));

		ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> FreezeManager.resetClient());
	}
}
