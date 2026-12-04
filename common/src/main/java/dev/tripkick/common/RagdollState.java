package dev.tripkick.common;

/**
 * Server-owned ragdoll lifecycle. Any new blocking collision restarts the
 * recovery delay; one uninterrupted second without collision is sufficient
 * to recover, including while the player is still airborne.
 */
public final class RagdollState {
    private boolean active;
    private boolean elytraFlying;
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
        previousCollision = false;
        clearSinceNanos = -1;
        accumulatedFallDistance = 0;
    }

    public void deactivate() {
        active = false;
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
     * Call once per server tick with a monotonic timestamp. The quiet timer
     * starts immediately when no collision is present. A new collision edge
     * clears it; continuous contact is treated as one collision event.
     */
    public boolean tick(boolean blockingCollision, long nowNanos, long recoveryNanos) {
        if (!active) {
            return false;
        }

        boolean newCollision = blockingCollision && !previousCollision;
        previousCollision = blockingCollision;

        if (newCollision) {
            clearSinceNanos = -1;
            return false;
        }

        if (blockingCollision) {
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
