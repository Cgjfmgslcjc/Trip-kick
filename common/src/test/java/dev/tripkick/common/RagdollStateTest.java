package dev.tripkick.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RagdollStateTest {
    @Test
    void collisionResetsContinuousRecoveryTimer() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        assertFalse(state.tick(false, 0, second));
        assertFalse(state.tick(false, 700_000_000L, second));
        assertFalse(state.tick(true, 800_000_000L, second));
        assertFalse(state.tick(false, 900_000_000L, second));
        assertFalse(state.tick(false, 1_800_000_000L, second));
        assertTrue(state.tick(false, 1_900_000_000L, second));
        assertFalse(state.isActive());
    }

    @Test
    void elytraAndRagdollCanOverlapAndSuppressRagdollLandingDamage() {
        var state = new RagdollState();
        state.activate();
        state.addFallDistance(12);
        state.setElytraFlying(true);

        assertTrue(state.isActive());
        assertTrue(state.isElytraFlying());
        assertEquals(0, state.consumeLandingDamageDistance());
        assertFalse(state.isActive());
    }
}
