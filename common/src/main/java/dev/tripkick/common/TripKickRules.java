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

    /** True when the target is behind the kicker and within kick reach. */
    public static boolean canRearKick(PlayerMotion kicker, PlayerMotion target, TripKickConfig config) {
        Vec3 offset = target.position().subtract(kicker.position());
        Vec3 horizontal = new Vec3(offset.x(), 0, offset.z());
        double distanceSquared = horizontal.horizontalLengthSquared();
        if (distanceSquared < 1.0e-9 || distanceSquared > config.rearKickRange() * config.rearKickRange()) {
            return false;
        }
        double alignment = kicker.horizontalLook().dot(horizontal.horizontalNormalize());
        return alignment <= -config.rearKickDotThreshold();
    }

    /** Kick launches the target along the attacker's forward direction. */
    public static Vec3 rearKickImpulse(PlayerMotion kicker, TripKickConfig config) {
        Vec3 forward = kicker.horizontalLook();
        return new Vec3(forward.x() * config.forwardImpulse(),
                config.upwardImpulse(),
                forward.z() * config.forwardImpulse());
    }
}
