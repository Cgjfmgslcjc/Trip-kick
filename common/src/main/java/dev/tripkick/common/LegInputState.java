package dev.tripkick.common;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Server-side view of each player's current held-key intent. */
public final class LegInputState {
    private static final ConcurrentMap<UUID, Boolean> EXTENDED = new ConcurrentHashMap<>();

    private LegInputState() {}

    public static void set(UUID playerId, boolean extended) {
        if (extended) {
            EXTENDED.put(playerId, true);
        } else {
            EXTENDED.remove(playerId);
        }
    }

    public static boolean isExtended(UUID playerId) {
        return EXTENDED.getOrDefault(playerId, false);
    }

    public static void forget(UUID playerId) {
        EXTENDED.remove(playerId);
    }
}
