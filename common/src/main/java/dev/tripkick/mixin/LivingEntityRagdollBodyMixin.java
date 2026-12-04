package dev.tripkick.mixin;

import dev.tripkick.common.ClientRagdollStates;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the body facing its server-synchronized ragdoll heading while the head looks around. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityRagdollBodyMixin {
    @Inject(method = "tickHeadTurn", at = @At("HEAD"), cancellable = true)
    private void tripkick$lockBodyYawDuringRagdoll(float yBodyRotT, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        ClientRagdollStates.Snapshot state = ClientRagdollStates.get(entity.getId());
        if (state == null || !state.active()) {
            return;
        }

        entity.setYBodyRot(state.bodyYaw());
        entity.yBodyRotO = state.bodyYaw();
        ci.cancel();
    }
}
