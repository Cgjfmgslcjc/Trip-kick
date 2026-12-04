package dev.tripkick.common;

/**
 * Server-owned ragdoll lifecycle. A new collision restarts the recovery delay.
 * Elytra is intentionally independent from ragdoll state.
 */
public final class RagdollState {
    private boolean active;
    private boolean elytraFlying;
    private boolean hasCollided;
    private boolean previousCollision;
    private long clearSinceNanos = -1;
    private double accumulatedFallDistance;

    public boolean isActive() {
        return active;
    }

    public boolean isElytraFlying() {
        return elytraFlying;
    }

    public void setElytraFlying(boolean flying) {
        this.elytraFlying = flying;
    }

    public double accumulatedFallDistance() {
        return accumulatedFallDistance;
    }

    public void activate() {
        active = true;
        hasCollided = false;
        previousCollision = false;
        clearSinceNanos = -1;
        accumulatedFallDistance = 0;
    }

    public void deactivate() {
        active = false;
        hasCollided = false;
        previousCollision = false;
        clearSinceNanos = -1;
        accumulatedFallDistance = 0;
    }

    public void addFallDistance(double distance) {
        if (active && distance > 0) {
            accumulatedFallDistance += distance;
        }
    }

    /**
     * Call once per server tick with a monotonic timestamp. Ragdoll cannot
     * recover before its first collision. A new collision edge resets the
     * one-second quiet period; continuous contact is treated as one collision.
     */
    public boolean tick(boolean blockingCollision, long nowNanos, long recoveryNanos) {
        if (!active) {
            return false;
        }

        boolean newCollision = blockingCollision && !previousCollision;
        previousCollision = blockingCollision;

        if (newCollision) {
            hasCollided = true;
            clearSinceNanos = -1;
            return false;
        }

        if (!hasCollided || blockingCollision) {
            return false;
        }

        if (clearSinceNanos < 0) {
            clearSinceNanos = nowNanos;
            return false;
        }

        if (nowNanos - clearSinceNanos >= recoveryNanos) {
            deactivate();
            return true;
        }
        return false;
    }

    /**
     * Consume accumulated ragdoll fall distance on landing. The platform
     * adapter should feed the returned distance into its normal damage
     * pipeline, then apply armor and resistance as usual.
     */
    public double consumeLandingDamageDistance() {
        double distance = active && !elytraFlying ? accumulatedFallDistance : 0;
        deactivate();
        return distance;
    }
}
