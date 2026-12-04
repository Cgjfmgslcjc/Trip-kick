package dev.tripkick.common;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Client-side replicated state cache, consumed by pose and body-rotation hooks. */
public final class ClientRagdollStates {
    public record Snapshot(boolean active, Vec3 impulse, float bodyYaw) {}

    private static final ConcurrentMap<Integer, Snapshot> STATES = new ConcurrentHashMap<>();

    private ClientRagdollStates() {}

    public static void apply(int entityId, boolean active, Vec3 impulse, float bodyYaw) {
        if (active) {
            STATES.put(entityId, new Snapshot(true, impulse, bodyYaw));
        } else {
            STATES.remove(entityId);
        }
    }

    public static Snapshot get(int entityId) {
        return STATES.get(entityId);
    }

    public static void clear() {
        STATES.clear();
    }
}
