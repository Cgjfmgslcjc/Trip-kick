package dev.tripkick.common;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Lightweight client-side articulated pose simulation. Server velocity samples
 * drive damped joint springs; this is pose physics, not a rigid-body engine.
 */
public final class RagdollPoseController {
    public record Pose(float bodyPitch, float bodyRoll, float headPitch,
            float rightArmPitch, float leftArmPitch, float rightArmRoll, float leftArmRoll,
            float rightLegPitch, float leftLegPitch, float rightLegRoll, float leftLegRoll) {}

    private static final int JOINTS = 11;
    private static final double STIFFNESS = 24.0;
    private static final double DAMPING = 8.5;
    private static final ConcurrentMap<Integer, Simulation> SIMULATIONS = new ConcurrentHashMap<>();

    private RagdollPoseController() {}

    public static Pose update(int entityId, Vec3 velocity, float bodyYaw, float ageInTicks) {
        Simulation simulation = SIMULATIONS.computeIfAbsent(entityId, ignored -> new Simulation(ageInTicks));
        return simulation.update(velocity, bodyYaw, ageInTicks);
    }

    public static void reset(int entityId) { SIMULATIONS.remove(entityId); }
    public static void clear() { SIMULATIONS.clear(); }

    private static final class Simulation {
        private final double[] angle = new double[JOINTS];
        private final double[] angularVelocity = new double[JOINTS];
        private double lastAge;
        private Vec3 lastVelocity = Vec3.ZERO;
        private boolean initialized;

        private Simulation(float ageInTicks) { lastAge = ageInTicks; }

        private Pose update(Vec3 velocity, float bodyYaw, float ageInTicks) {
            double dt = Math.max(0.0, Math.min(0.05, (ageInTicks - lastAge) / 20.0));
            lastAge = ageInTicks;

            double yaw = Math.toRadians(bodyYaw);
            double sin = Math.sin(yaw), cos = Math.cos(yaw);
            double lateral = velocity.x() * cos + velocity.z() * sin;
            double forward = -velocity.x() * sin + velocity.z() * cos;
            double vertical = velocity.y();
            double lateralAcceleration = 0, forwardAcceleration = 0, verticalAcceleration = 0;
            if (dt > 1.0e-5) {
                lateralAcceleration = ((velocity.x() - lastVelocity.x()) * cos
                        + (velocity.z() - lastVelocity.z()) * sin) / dt;
                forwardAcceleration = (-(velocity.x() - lastVelocity.x()) * sin
                        + (velocity.z() - lastVelocity.z()) * cos) / dt;
                verticalAcceleration = (velocity.y() - lastVelocity.y()) / dt;
            }
            lastVelocity = velocity;

            double[] target = targets(lateral, forward, vertical,
                    lateralAcceleration, forwardAcceleration, verticalAcceleration);
            if (!initialized) {
                System.arraycopy(target, 0, angle, 0, JOINTS);
                initialized = true;
            } else if (dt > 0) {
                int steps = Math.max(1, (int) Math.ceil(dt / 0.0125));
                double step = dt / steps;
                for (int s = 0; s < steps; s++) {
                    for (int i = 0; i < JOINTS; i++) {
                        double acceleration = (target[i] - angle[i]) * STIFFNESS
                                - angularVelocity[i] * DAMPING;
                        angularVelocity[i] += acceleration * step;
                        angle[i] += angularVelocity[i] * step;
                    }
                }
            }
            return new Pose((float) angle[0], (float) angle[1], (float) angle[2],
                    (float) angle[3], (float) angle[4], (float) angle[5], (float) angle[6],
                    (float) angle[7], (float) angle[8], (float) angle[9], (float) angle[10]);
        }

        private static double[] targets(double lateral, double forward, double vertical,
                double lateralAcceleration, double forwardAcceleration, double verticalAcceleration) {
            double side = clamp(lateral, -3.5, 3.5);
            double front = clamp(forward, -3.5, 3.5);
            double up = clamp(vertical, -3.0, 3.0);
            double sideKick = clamp(lateralAcceleration * 0.025, -0.65, 0.65);
            double frontKick = clamp(forwardAcceleration * 0.018, -0.55, 0.55);
            double verticalKick = clamp(verticalAcceleration * 0.012, -0.35, 0.35);
            return new double[] {
                    1.30 - up * 0.12 + verticalKick * 0.35 + front * 0.025,
                    clamp(-side * 0.17 - sideKick * 0.35, -0.68, 0.68),
                    -0.16 - up * 0.06,
                    0.42 - front * 0.08 - frontKick - sideKick * 0.25,
                    0.42 - front * 0.08 + frontKick + sideKick * 0.25,
                    -0.68 - side * 0.09 - sideKick,
                    0.68 + side * 0.09 + sideKick,
                    -0.20 + front * 0.055 + frontKick * 0.35,
                    -0.32 + front * 0.055 - frontKick * 0.35,
                    -0.12 - side * 0.035,
                    0.12 - side * 0.035
            };
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
