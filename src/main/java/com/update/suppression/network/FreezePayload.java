package com.update.suppression.network;

import com.update.suppression.UpdateSuppression;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record FreezePayload(boolean frozen) implements CustomPacketPayload {
	public static final FreezePayload FROZEN = new FreezePayload(true);
	public static final FreezePayload UNFROZEN = new FreezePayload(false);

	public static final CustomPacketPayload.Type<FreezePayload> TYPE =
		new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(UpdateSuppression.MOD_ID, "freeze_state"));

	public static final StreamCodec<FriendlyByteBuf, FreezePayload> STREAM_CODEC =
		CustomPacketPayload.codec(FreezePayload::write, FreezePayload::new);

	private FreezePayload(FriendlyByteBuf input) {
		this(input.readBoolean());
	}

	private void write(FriendlyByteBuf output) {
		output.writeBoolean(this.frozen);
	}

	public static FreezePayload of(boolean frozen) {
		return frozen ? FROZEN : UNFROZEN;
	}

	@Override
	public CustomPacketPayload.Type<FreezePayload> type() {
		return TYPE;
	}
}
