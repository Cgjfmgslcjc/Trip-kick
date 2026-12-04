package dev.tripkick.common.network;

import dev.tripkick.common.TripKick;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client intent only; the server decides whether it can affect another player. */
public record LegInputPayload(boolean extended) implements CustomPacketPayload {
    public static final Type<LegInputPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(TripKick.MOD_ID, "leg_input"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LegInputPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, LegInputPayload::extended,
                    LegInputPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
