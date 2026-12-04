package dev.tripkick.common.network;

import dev.tripkick.common.TripKick;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Replicates server-approved ragdoll state and launch impulse to clients. */
public record RagdollSyncPayload(
        int entityId,
        boolean active,
        double impulseX,
        double impulseY,
        double impulseZ
) implements CustomPacketPayload {
    public static final Type<RagdollSyncPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(TripKick.MOD_ID, "ragdoll_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RagdollSyncPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, RagdollSyncPayload::entityId,
                    ByteBufCodecs.BOOL, RagdollSyncPayload::active,
                    ByteBufCodecs.DOUBLE, RagdollSyncPayload::impulseX,
                    ByteBufCodecs.DOUBLE, RagdollSyncPayload::impulseY,
                    ByteBufCodecs.DOUBLE, RagdollSyncPayload::impulseZ,
                    RagdollSyncPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
