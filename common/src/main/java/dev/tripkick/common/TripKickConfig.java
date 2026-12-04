package dev.tripkick.common;

/** Tunable gameplay parameters. Distances are measured in blocks. */
public record TripKickConfig(
        double tripRange,
        double tripHalfWidth,
        double tripFrontDotThreshold,
        double rearKickRange,
        double rearKickDotThreshold,
        double forwardImpulse,
        double upwardImpulse,
        long recoveryNanos,
        long kickCooldownNanos
) {
    public static final TripKickConfig DEFAULT = new TripKickConfig(
            1.65, 0.62, 0.15,
            1.8, 0.35,
            1.25, 0.48,
            1_000_000_000L,
            700_000_000L
    );

    public TripKickConfig {
        if (tripRange <= 0 || tripHalfWidth <= 0 || rearKickRange <= 0) {
            throw new IllegalArgumentException("Ranges must be positive");
        }
        if (tripFrontDotThreshold < -1 || tripFrontDotThreshold > 1
                || rearKickDotThreshold < -1 || rearKickDotThreshold > 1) {
            throw new IllegalArgumentException("Dot thresholds must be in [-1, 1]");
        }
        if (forwardImpulse < 0 || upwardImpulse < 0
                || recoveryNanos <= 0 || kickCooldownNanos < 0) {
            throw new IllegalArgumentException("Impulse and timer values are invalid");
        }
    }
}
