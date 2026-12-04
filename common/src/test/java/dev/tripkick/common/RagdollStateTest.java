package dev.tripkick.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RagdollStateTest {
    @Test
    void firstCollisionStartsRecoveryAndLaterCollisionResetsIt() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        // It must not recover before the first impact.
        assertFalse(state.tick(false, 0, second));
        assertFalse(state.tick(false, 500_000_000L, second));

        // First collision; sustained contact counts as one collision event.
        assertFalse(state.tick(true, 600_000_000L, second));
        assertFalse(state.tick(true, 800_000_000L, second));

        // Quiet time starts after contact ends.
        assertFalse(state.tick(false, 900_000_000L, second));
        assertFalse(state.tick(false, 1_700_000_000L, second));

        // A new collision resets the full recovery delay.
        assertFalse(state.tick(true, 1_800_000_000L, second));
        assertFalse(state.tick(false, 1_900_000_000L, second));
        assertFalse(state.tick(false, 2_800_000_000L, second));
        assertTrue(state.tick(false, 2_900_000_000L, second));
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

    @Test
    void landingDistanceCanBeConsumedWhenElytraIsNotActive() {
        var state = new RagdollState();
        state.activate();
        state.addFallDistance(8.5);

        assertEquals(8.5, state.consumeLandingDamageDistance());
        assertFalse(state.isActive());
    }
}
