package dev.tripkick.neoforge;

import dev.architectury.networking.NetworkManager;
import dev.tripkick.common.TripKick;
import dev.tripkick.common.network.CloseInventoryPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@Mod(TripKick.MOD_ID)
public final class TripKickNeoForge {
    public TripKickNeoForge() {
        TripKick.initialize();
        NeoForge.EVENT_BUS.addListener(this::onLivingDamage);
    }

    private void onLivingDamage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getHealthDamage() > 0) {
            NetworkManager.sendToPlayer(player, CloseInventoryPayload.INSTANCE);
        }
    }
}
