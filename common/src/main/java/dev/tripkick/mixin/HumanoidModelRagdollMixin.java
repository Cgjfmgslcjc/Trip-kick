package dev.tripkick.mixin;

import dev.tripkick.common.ClientRagdollStates;
import dev.tripkick.common.RagdollPoseController;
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

/** Applies an interpolated, velocity-driven articulated ragdoll pose. */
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
        if (!(state instanceof AvatarRenderState avatar)) return;
        ClientRagdollStates.Snapshot ragdoll = ClientRagdollStates.get(avatar.id);
        if (ragdoll == null || !ragdoll.active()) return;

        RagdollPoseController.Pose pose = RagdollPoseController.update(
                avatar.id, ragdoll.velocity(), ragdoll.bodyYaw(), state.ageInTicks);
        body.xRot = pose.bodyPitch();
        body.zRot = pose.bodyRoll();
        head.xRot += pose.headPitch();
        rightArm.xRot = pose.rightArmPitch();
        leftArm.xRot = pose.leftArmPitch();
        rightArm.zRot = pose.rightArmRoll();
        leftArm.zRot = pose.leftArmRoll();
        rightLeg.xRot = pose.rightLegPitch();
        leftLeg.xRot = pose.leftLegPitch();
        rightLeg.zRot = pose.rightLegRoll();
        leftLeg.zRot = pose.leftLegRoll();
    }
}
