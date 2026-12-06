package dev.tripkick.common;

/**
 * Server-owned ragdoll lifecycle and collision-impact accounting.
 *
 * A ragdoll's first collision always produces a small impact-damage event.
 * Later collision events only produce fall damage when the player has dropped
 * more than the configured vertical threshold since the previous collision.
 * Continuous contact is one event, not a stream of repeated impacts.
 */
public final class RagdollState {
    public record CollisionImpact(boolean newImpact, double fallDamageDistance) {
        public static final CollisionImpact NONE = new CollisionImpact(false, 0);
    }

    private boolean active;
    private float bodyYaw;
    private boolean elytraFlying;
    private boolean previousCollision;
    private boolean hasCollided;
    private double lastCollisionY;
    private long clearSinceNanos = -1;
    private long recoveryBlockedUntilNanos;
    private boolean suppressCollisionDamage;
    private double accumulatedFallDistance;

    public static final double COLLISION_FALL_THRESHOLD = 2.5;
    private static final double FIRST_IMPACT_DAMAGE_DISTANCE = 4.0;

    public boolean isActive() {
        return active;
    }

    public float bodyYaw() {
        return bodyYaw;
    }

    public boolean hasCollided() {
        return hasCollided;
    }

    public void setBodyYaw(float bodyYaw) {
        this.bodyYaw = bodyYaw;
    }

    public boolean isElytraFlying() {
        return elytraFlying;
    }

    public void setElytraFlying(boolean flying) {
        this.elytraFlying = flying;
    }

    /** Retained for compatibility with callers that inspect legacy tracking. */
    public double accumulatedFallDistance() {
        return accumulatedFallDistance;
    }

    public void activate() {
        active = true;
        elytraFlying = false;
        previousCollision = false;
        hasCollided = false;
        lastCollisionY = 0;
        clearSinceNanos = -1;
        recoveryBlockedUntilNanos = 0;
        suppressCollisionDamage = false;
        accumulatedFallDistance = 0;
    }

    public void setSuppressCollisionDamage(boolean suppress) {
        suppressCollisionDamage = suppress;
    }

    /** Prevent automatic recovery until the supplied monotonic timestamp. */
    public void holdRecoveryUntil(long untilNanos) {
        if (active) {
            recoveryBlockedUntilNanos = Math.max(recoveryBlockedUntilNanos, untilNanos);
        }
    }

    public void deactivate() {
        active = false;
        previousCollision = false;
        hasCollided = false;
        clearSinceNanos = -1;
        recoveryBlockedUntilNanos = 0;
        suppressCollisionDamage = false;
        accumulatedFallDistance = 0;
    }

    public void addFallDistance(double distance) {
        if (active && distance > 0) {
            accumulatedFallDistance += distance;
        }
    }

    /**
     * Observe one server-side collision sample. Only a false-to-true edge is
     * a new impact. The first impact always requests one point of fall damage
     * (represented by vanilla fall distance 4); later impacts require a drop
     * greater than 2.5 blocks since the previous impact.
     *
     * The returned distance is intended for LivingEntity.causeFallDamage().
     */
    public CollisionImpact observeCollision(
            boolean blockingCollision,
            double currentY,
            long nowNanos,
            boolean suppressDamage
    ) {
        if (!active) {
            return CollisionImpact.NONE;
        }

        boolean newCollision = blockingCollision && !previousCollision;
        previousCollision = blockingCollision;

        if (!newCollision) {
            return CollisionImpact.NONE;
        }

        clearSinceNanos = nowNanos;
        double damageDistance = 0;

        if (!suppressDamage && !suppressCollisionDamage) {
            if (!hasCollided) {
                damageDistance = FIRST_IMPACT_DAMAGE_DISTANCE;
            } else {
                double verticalDrop = lastCollisionY - currentY;
                if (verticalDrop > COLLISION_FALL_THRESHOLD) {
                    // Vanilla subtracts its normal 3-block safe distance.
                    // This leaves only the amount exceeding our 2.5-block rule.
                    damageDistance = verticalDrop + 0.5;
                }
            }
        }

        hasCollided = true;
        lastCollisionY = currentY;
        return new CollisionImpact(true, damageDistance);
    }

    /** Call once per server tick with a monotonic timestamp. */
    public boolean tick(long nowNanos, long recoveryNanos) {
        if (!active) {
            return false;
        }

        if (nowNanos < recoveryBlockedUntilNanos) {
            // Keep the recovery window fresh while a manual test is in progress.
            clearSinceNanos = nowNanos;
            return false;
        }

        if (clearSinceNanos < 0) {
            clearSinceNanos = nowNanos;
        }

        if (nowNanos - clearSinceNanos >= recoveryNanos) {
            deactivate();
            return true;
        }
        return false;
    }

    /**
     * Legacy landing-distance hook. Collision impacts are now handled at the
     * moment they occur, so this no longer carries a second damage settlement.
     */
    public double consumeLandingDamageDistance() {
        double distance = active && !elytraFlying ? accumulatedFallDistance : 0;
        deactivate();
        return distance;
    }
}
