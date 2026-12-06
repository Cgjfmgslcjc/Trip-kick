package dev.tripkick.common.network;

import dev.tripkick.common.TripKick;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client request to activate a short self-ragdoll test on the authoritative server. */
public record RagdollTestPayload() implements CustomPacketPayload {
    public static final Type<RagdollTestPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(TripKick.MOD_ID, "ragdoll_test"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RagdollTestPayload> CODEC =
            StreamCodec.unit(new RagdollTestPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
