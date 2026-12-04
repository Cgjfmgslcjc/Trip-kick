package dev.tripkick.common;

/** Pure gameplay geometry. Call only with server-authoritative player snapshots. */
public final class TripKickRules {
    private TripKickRules() {}

    /**
     * True when target is in front of the kicker, inside the forward reach,
     * and close enough to the forward axis to intersect the trip lane.
     */
    public static boolean canTrip(PlayerMotion kicker, PlayerMotion target, TripKickConfig config) {
        Vec3 offset = target.position().subtract(kicker.position());
        if (Math.abs(offset.y()) > 1.0) {
            return false;
        }
        Vec3 forward = kicker.horizontalLook();
        Vec3 horizontal = new Vec3(offset.x(), 0, offset.z());
        double forwardDistance = horizontal.dot(forward);

        if (forwardDistance <= 0 || forwardDistance > config.tripRange()) {
            return false;
        }
        if (forwardDistance / Math.max(horizontal.length(), 1.0e-9)
                < config.tripFrontDotThreshold()) {
            return false;
        }

        double lateralSquared = Math.max(0,
                horizontal.horizontalLengthSquared() - forwardDistance * forwardDistance);
        return lateralSquared <= config.tripHalfWidth() * config.tripHalfWidth();
    }

    /**
     * True when the kicker is behind the target, both players are facing the
     * same direction, and the target is within kick reach.
     */
    public static boolean canRearKick(PlayerMotion kicker, PlayerMotion target, TripKickConfig config) {
        Vec3 offset = target.position().subtract(kicker.position());
        if (Math.abs(offset.y()) > 1.0) {
            return false;
        }
        Vec3 horizontal = new Vec3(offset.x(), 0, offset.z());
        double distanceSquared = horizontal.horizontalLengthSquared();
        if (distanceSquared < 1.0e-9
                || distanceSquared > config.rearKickRange() * config.rearKickRange()) {
            return false;
        }

        Vec3 towardTarget = horizontal.horizontalNormalize();
        double kickerAlignment = kicker.horizontalLook().dot(towardTarget);
        double targetFacingAway = target.horizontalLook().dot(towardTarget);
        return kickerAlignment >= config.rearKickDotThreshold()
                && targetFacingAway >= config.rearKickDotThreshold();
    }

    /** A trip adds a small forward/upward shove so the target actually stumbles. */
    public static Vec3 tripImpulse(PlayerMotion kicker, TripKickConfig config) {
        Vec3 forward = kicker.horizontalLook();
        return new Vec3(
                forward.x() * config.forwardImpulse() * 0.18,
                config.upwardImpulse() * 0.25,
                forward.z() * config.forwardImpulse() * 0.18
        );
    }

    /** A rear kick sends the target along the direction they were facing. */
    public static Vec3 rearKickImpulse(PlayerMotion target, TripKickConfig config) {
        Vec3 forward = target.horizontalLook();
        return new Vec3(forward.x() * config.forwardImpulse(),
                config.upwardImpulse(),
                forward.z() * config.forwardImpulse());
    }
}
