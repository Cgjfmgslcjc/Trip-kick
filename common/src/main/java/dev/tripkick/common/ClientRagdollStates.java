package dev.tripkick.common;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Client-side replicated state cache, consumed by pose and body-rotation hooks. */
public final class ClientRagdollStates {
    public record Snapshot(boolean active, Vec3 impulse, Vec3 velocity, float bodyYaw) {}
    private static final ConcurrentMap<Integer, Snapshot> STATES = new ConcurrentHashMap<>();

    private ClientRagdollStates() {}

    public static void apply(int entityId, boolean active, Vec3 impulse, Vec3 velocity, float bodyYaw) {
        if (active) {
            STATES.compute(entityId, (ignored, previous) -> {
                Vec3 launchImpulse = impulse.lengthSquared() > 1.0e-8
                        ? impulse : previous == null ? Vec3.ZERO : previous.impulse();
                return new Snapshot(true, launchImpulse, velocity, bodyYaw);
            });
        } else {
            STATES.remove(entityId);
            RagdollPoseController.reset(entityId);
        }
    }

    public static Snapshot get(int entityId) { return STATES.get(entityId); }

    public static void clear() {
        STATES.clear();
        RagdollPoseController.clear();
    }
}
