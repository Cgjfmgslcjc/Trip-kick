package dev.tripkick.common;

import net.minecraft.client.player.LocalPlayer;

/**
 * Keeps the local player's body orientation stable while allowing a limited
 * first-person look offset during ragdoll. Camera application is performed
 * from CameraRagdollMixin after vanilla camera alignment.
 */
public final class RagdollCameraController {
    public static final float MAX_YAW_OFFSET = 65.0f;
    public static final float MAX_PITCH_OFFSET = 35.0f;

    public record View(float yaw, float pitch, float yawOffset, float pitchOffset) {}

    private static boolean active;
    private static float bodyYaw;
    private static float bodyPitch;
    private static float lastYawOffset;
    private static float lastPitchOffset;

    private RagdollCameraController() {}

    public static void start(LocalPlayer player) {
        if (active) {
            return;
        }
        bodyYaw = player.getYRot();
        bodyPitch = player.getXRot();
        lastYawOffset = 0;
        lastPitchOffset = 0;
        active = true;
    }

    public static void stop(LocalPlayer player) {
        if (active && player != null) {
            player.setYRot(bodyYaw);
            player.setXRot(bodyPitch);
        }
        active = false;
        lastYawOffset = 0;
        lastPitchOffset = 0;
    }

    public static boolean isActive() {
        return active;
    }

    public static float yawOffset() {
        return lastYawOffset;
    }

    public static float pitchOffset() {
        return lastPitchOffset;
    }

    /**
     * Reads the vanilla mouse-updated player rotation, clamps it around the
     * ragdoll's entry orientation, then restores the body's stable rotation.
     */
    public static View captureViewAndLockBody(LocalPlayer player) {
        if (!active) {
            return new View(player.getYRot(), player.getXRot(), 0, 0);
        }

        float yawOffset = clamp(wrapDegrees(player.getYRot() - bodyYaw),
                -MAX_YAW_OFFSET, MAX_YAW_OFFSET);
        float pitchOffset = clamp(wrapDegrees(player.getXRot() - bodyPitch),
                -MAX_PITCH_OFFSET, MAX_PITCH_OFFSET);

        lastYawOffset = yawOffset;
        lastPitchOffset = pitchOffset;

        player.setYRot(bodyYaw);
        player.setXRot(bodyPitch);

        float cameraPitch = clamp(bodyPitch + pitchOffset, -89.0f, 89.0f);
        return new View(bodyYaw + yawOffset, cameraPitch, yawOffset, pitchOffset);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float wrapDegrees(float degrees) {
        float wrapped = degrees % 360.0f;
        if (wrapped >= 180.0f) {
            wrapped -= 360.0f;
        }
        if (wrapped < -180.0f) {
            wrapped += 360.0f;
        }
        return wrapped;
    }
}
