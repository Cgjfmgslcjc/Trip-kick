package dev.tripkick.common;

/** Snapshot of the minimum motion data needed for server-side hit validation. */
public record PlayerMotion(Vec3 position, Vec3 lookDirection) {
    public PlayerMotion {
        if (position == null || lookDirection == null) {
            throw new IllegalArgumentException("Position and look direction are required");
        }
    }

    public Vec3 horizontalLook() {
        return lookDirection.horizontalNormalize();
    }
}
