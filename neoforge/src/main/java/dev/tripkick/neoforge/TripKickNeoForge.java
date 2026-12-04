package dev.tripkick.neoforge;

import dev.tripkick.common.TripKick;
import net.neoforged.fml.common.Mod;

@Mod(TripKick.MOD_ID)
public final class TripKickNeoForge {
    public TripKickNeoForge() {
        TripKick.initialize();
    }
}
