package dev.tripkick.fabric;

import dev.tripkick.common.TripKick;
import net.fabricmc.api.ModInitializer;

public final class TripKickFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        TripKick.initialize();
    }
}
