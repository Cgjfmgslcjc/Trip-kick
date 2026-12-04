package dev.tripkick.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RagdollStateTest {
    @Test
    void recoversAfterOneCollisionFreeSecondEvenWhileAirborne() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        assertFalse(state.tick(false, 0, second));
        assertFalse(state.tick(false, 999_999_999L, second));
        assertTrue(state.tick(false, second, second));
        assertFalse(state.isActive());
    }

    @Test
    void aNewCollisionResetsTheFullRecoveryDelay() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        // The initial collision-free period begins immediately.
        assertFalse(state.tick(false, 0, second));
        assertFalse(state.tick(false, 500_000_000L, second));

        // A collision interrupts and resets the quiet period.
        assertFalse(state.tick(true, 600_000_000L, second));
        assertFalse(state.tick(true, 800_000_000L, second));

        // The timer starts again after contact ends.
        assertFalse(state.tick(false, 900_000_000L, second));
        assertFalse(state.tick(false, 1_899_999_999L, second));

        // A second collision restarts it again.
        assertFalse(state.tick(true, 1_950_000_000L, second));
        assertFalse(state.tick(false, 2_000_000_000L, second));
        assertFalse(state.tick(false, 2_999_999_999L, second));
        assertTrue(state.tick(false, 3_000_000_000L, second));
        assertFalse(state.isActive());
    }

    @Test
    void continuousContactDoesNotResetTimerEveryTick() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        assertFalse(state.tick(true, 0, second));
        assertFalse(state.tick(true, 500_000_000L, second));
        assertFalse(state.tick(false, 600_000_000L, second));
        assertFalse(state.tick(false, 1_599_999_999L, second));
        assertTrue(state.tick(false, 1_600_000_000L, second));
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
