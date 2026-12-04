package dev.tripkick.common.network;

import dev.tripkick.common.TripKick;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Sent after confirmed player damage so the client can close its inventory UI. */
public record CloseInventoryPayload() implements CustomPacketPayload {
    public static final CloseInventoryPayload INSTANCE = new CloseInventoryPayload();

    public static final Type<CloseInventoryPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(TripKick.MOD_ID, "close_inventory"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CloseInventoryPayload> CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
