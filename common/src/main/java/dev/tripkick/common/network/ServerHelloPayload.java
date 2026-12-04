package dev.tripkick.common.network;

import dev.tripkick.common.TripKick;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Paper bridge handshake. Protocol version 1 uses the shared TripKick payload IDs. */
public record ServerHelloPayload(int protocolVersion) implements CustomPacketPayload {
    public static final int CURRENT_PROTOCOL = 1;
    public static final Type<ServerHelloPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(TripKick.MOD_ID, "server_hello"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerHelloPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT,
                    ServerHelloPayload::protocolVersion, ServerHelloPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
