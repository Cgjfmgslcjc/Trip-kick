package dev.tripkick.common;

/**
 * Server-owned ragdoll lifecycle. A collision restarts the full recovery delay.
 * Elytra is intentionally independent from ragdoll state.
 */
public final class RagdollState {
    private boolean active;
    private boolean elytraFlying;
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
        clearSinceNanos = -1;
        accumulatedFallDistance = 0;
    }

    public void deactivate() {
        active = false;
        clearSinceNanos = -1;
        accumulatedFallDistance = 0;
    }

    public void addFallDistance(double distance) {
        if (active && distance > 0) {
            accumulatedFallDistance += distance;
        }
    }

    /** Call once per server tick with a monotonic timestamp. */
    public boolean tick(boolean blockingCollision, long nowNanos, long recoveryNanos) {
        if (!active) {
            return false;
        }
        if (blockingCollision) {
            clearSinceNanos = -1;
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
     * Consume the accumulated ragdoll fall distance on landing.
     * The platform adapter should feed the returned distance into its normal
     * damage pipeline, then apply armor/resistance as usual.
     */
    public double consumeLandingDamageDistance() {
        double distance = active && !elytraFlying ? accumulatedFallDistance : 0;
        deactivate();
        return distance;
    }
}
