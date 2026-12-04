package dev.tripkick.mixin;

import dev.tripkick.common.RagdollCameraController;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the camera at the player's head and restricts ragdoll look movement. */
@Mixin(Camera.class)
public abstract class CameraRagdollMixin {
    @Shadow
    protected abstract void setPosition(Vec3 position);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot, float roll);

    @Shadow
    private boolean detached;

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void tripkick$applyHeadCamera(float partialTicks, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Camera camera = (Camera) (Object) this;

        if (player == null || camera.entity() != player
                || !RagdollCameraController.isActive()) {
            return;
        }

        RagdollCameraController.View view =
                RagdollCameraController.captureViewAndLockBody(player);

        // Ragdoll view is always first-person: no orbiting or detached camera.
        this.detached = false;

        // The vanilla eye position is the player's head anchor and is
        // interpolated with the same partial tick as the rendered player.
        setPosition(player.getEyePosition(partialTicks));
        setRotation(view.yaw(), view.pitch(), 0.0f);
    }
}
