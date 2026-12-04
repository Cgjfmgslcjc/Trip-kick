package dev.tripkick.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RagdollStateTest {
    @Test
    void recoversAfterOneCollisionFreeSecondWhileAirborne() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        assertFalse(state.tick(false, 0, second));
        assertFalse(state.tick(false, 999_999_999L, second));
        assertTrue(state.tick(false, second, second));
        assertFalse(state.isActive());
    }

    @Test
    void aCollisionRestartsTheTimerAndSustainedContactCountsOnce() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        assertFalse(state.tick(false, 0, second));
        assertFalse(state.tick(false, 500_000_000L, second));

        // Impact resets the timer; continuous contact is not a new impact.
        assertFalse(state.tick(true, 600_000_000L, second));
        assertFalse(state.tick(true, 800_000_000L, second));
        assertFalse(state.tick(true, 1_500_000_000L, second));
        assertFalse(state.tick(false, 1_599_999_999L, second));
        assertTrue(state.tick(false, 1_600_000_000L, second));
        assertFalse(state.isActive());
    }

    @Test
    void aSecondSeparatedCollisionRestartsTheTimerAgain() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        assertFalse(state.tick(false, 0, second));
        assertFalse(state.tick(true, 100_000_000L, second));
        assertFalse(state.tick(false, 200_000_000L, second));
        assertFalse(state.tick(true, 700_000_000L, second));
        assertFalse(state.tick(false, 800_000_000L, second));
        assertFalse(state.tick(false, 1_699_999_999L, second));
        assertTrue(state.tick(false, 1_700_000_000L, second));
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
