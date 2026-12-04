package dev.tripkick.common;

import net.minecraft.client.player.LocalPlayer;

/**
 * Keeps the local player's body orientation stable while the vanilla player
 * rotation remains the actual view direction for picking and interaction.
 */
public final class RagdollCameraController {
    public static final float MAX_YAW_OFFSET = 65.0f;
    public static final float MAX_PITCH_OFFSET = 35.0f;

    public record View(float yaw, float pitch, float yawOffset, float pitchOffset) {}

    private static boolean active;
    private static LocalPlayer owner;
    private static float bodyYaw;
    private static float entryYaw;
    private static float entryPitch;
    private static float lastYawOffset;
    private static float lastPitchOffset;

    private RagdollCameraController() {}

    public static void start(LocalPlayer player, float synchronizedBodyYaw) {
        if (active && owner == player) {
            return;
        }
        active = false;
        owner = player;
        entryYaw = player.getYRot();
        entryPitch = player.getXRot();
        bodyYaw = synchronizedBodyYaw;
        lastYawOffset = 0;
        lastPitchOffset = 0;
        player.setYBodyRot(bodyYaw);
        player.setYHeadRot(entryYaw);
        player.yBodyRotO = bodyYaw;
        active = true;
    }

    public static void stop(LocalPlayer player) {
        if (active && owner == player && player != null) {
            player.setYBodyRot(player.getYRot());
            player.setYHeadRot(player.getYRot());
        }
        active = false;
        owner = null;
        lastYawOffset = 0;
        lastPitchOffset = 0;
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isActiveFor(LocalPlayer player) {
        return active && owner == player;
    }

    public static float yawOffset() {
        return lastYawOffset;
    }

    public static float pitchOffset() {
        return lastPitchOffset;
    }

    /**
     * Clamps the actual player view rotation instead of resetting it to the
     * body rotation. This keeps crosshair picking and interactions aligned
     * with the camera while the body yaw remains independently locked.
     */
    public static View captureAndClampView(LocalPlayer player) {
        if (!active) {
            return new View(player.getYRot(), player.getXRot(), 0, 0);
        }

        float yawOffset = clamp(wrapDegrees(player.getYRot() - entryYaw),
                -MAX_YAW_OFFSET, MAX_YAW_OFFSET);
        float pitchOffset = clamp(wrapDegrees(player.getXRot() - entryPitch),
                -MAX_PITCH_OFFSET, MAX_PITCH_OFFSET);

        lastYawOffset = yawOffset;
        lastPitchOffset = pitchOffset;

        float viewYaw = entryYaw + yawOffset;
        float viewPitch = clamp(entryPitch + pitchOffset, -89.0f, 89.0f);

        player.setYRot(viewYaw);
        player.setXRot(viewPitch);
        player.setYHeadRot(viewYaw);
        player.setYBodyRot(bodyYaw);

        return new View(viewYaw, viewPitch, yawOffset, pitchOffset);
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
