package dev.tripkick.mixin;

import dev.tripkick.common.ClientRagdollStates;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** First-pass articulated pose. Physics and interpolation will replace these fixed angles. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelRagdollMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void tripkick$applyRagdollPose(HumanoidRenderState state, CallbackInfo ci) {
        if (!(state instanceof AvatarRenderState avatar)) {
            return;
        }

        ClientRagdollStates.Snapshot ragdoll = ClientRagdollStates.get(avatar.id);
        if (ragdoll == null || !ragdoll.active()) {
            return;
        }

        float roll = (float) Math.max(-0.35, Math.min(0.35, ragdoll.impulse().x() * 0.12));
        body.xRot = 1.42f;
        body.zRot = roll;
        head.xRot = -0.18f;
        rightArm.xRot = 0.55f;
        leftArm.xRot = 0.55f;
        rightArm.zRot = -0.72f;
        leftArm.zRot = 0.72f;
        rightLeg.xRot = -0.22f;
        leftLeg.xRot = -0.34f;
        rightLeg.zRot = -0.12f;
        leftLeg.zRot = 0.12f;
    }
}
