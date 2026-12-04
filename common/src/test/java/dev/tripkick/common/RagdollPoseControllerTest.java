package dev.tripkick.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RagdollPoseControllerTest {
    @Test
    void velocityChangesDriveIndependentJointAngles() {
        RagdollPoseController.reset(42);
        var resting = RagdollPoseController.update(42, Vec3.ZERO, 0, 0);
        var moving = RagdollPoseController.update(42, new Vec3(2.5, 0.8, 1.2), 0, 1);

        assertNotEquals(resting.bodyRoll(), moving.bodyRoll());
        assertNotEquals(resting.rightArmRoll(), moving.rightArmRoll());
        assertNotEquals(resting.leftLegPitch(), moving.leftLegPitch());
        assertTrue(Float.isFinite(moving.bodyPitch()));
        assertTrue(Float.isFinite(moving.rightArmPitch()));
    }

    @Test
    void controllerCanBeResetForEntityReuse() {
        RagdollPoseController.reset(43);
        var first = RagdollPoseController.update(43, Vec3.ZERO, 0, 0);
        RagdollPoseController.reset(43);
        var second = RagdollPoseController.update(43, Vec3.ZERO, 0, 0);

        assertEquals(first, second);
    }
}
