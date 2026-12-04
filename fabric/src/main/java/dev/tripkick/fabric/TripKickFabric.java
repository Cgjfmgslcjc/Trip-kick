package dev.tripkick.fabric;

import dev.architectury.networking.NetworkManager;
import dev.tripkick.common.TripKick;
import dev.tripkick.common.network.CloseInventoryPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;

public final class TripKickFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        TripKick.initialize();

        ServerLivingEntityEvents.AFTER_DAMAGE.register(
                (entity, source, baseDamageTaken, damageTaken, blocked) -> {
                    if (entity instanceof ServerPlayer player && damageTaken > 0) {
                        NetworkManager.sendToPlayer(player, CloseInventoryPayload.INSTANCE);
                    }
                }
        );
    }
}
