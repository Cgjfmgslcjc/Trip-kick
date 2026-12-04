package dev.tripkick.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RagdollStateTest {
    @Test
    void firstCollisionAlwaysDealsImpactDamageEvenOnFlatGround() {
        var state = new RagdollState();
        state.activate();

        var impact = state.observeCollision(true, 64.0, 0, false);

        assertTrue(impact.newImpact());
        assertEquals(4.0, impact.fallDamageDistance());
    }

    @Test
    void sustainedContactDoesNotRepeatImpactDamage() {
        var state = new RagdollState();
        state.activate();

        assertEquals(4.0, state.observeCollision(true, 64.0, 0, false).fallDamageDistance());
        assertEquals(0, state.observeCollision(true, 64.0, 100, false).fallDamageDistance());
        assertEquals(0, state.observeCollision(true, 64.0, 200, false).fallDamageDistance());
    }

    @Test
    void secondCollisionOnlyDealsFallDamageWhenDropExceedsTwoPointFiveBlocks() {
        var state = new RagdollState();
        state.activate();

        state.observeCollision(true, 70.0, 0, false);
        state.observeCollision(false, 70.0, 100, false);
        var smallDrop = state.observeCollision(true, 67.5, 200, false);

        assertTrue(smallDrop.newImpact());
        assertEquals(0, smallDrop.fallDamageDistance());
    }

    @Test
    void rollingDownSlopeDoesNotRepeatedlyDealFallDamage() {
        var state = new RagdollState();
        state.activate();

        state.observeCollision(true, 70.0, 0, false);
        state.observeCollision(false, 70.0, 100, false);
        assertEquals(0, state.observeCollision(true, 69.0, 200, false).fallDamageDistance());
        state.observeCollision(false, 69.0, 300, false);
        assertEquals(0, state.observeCollision(true, 68.0, 400, false).fallDamageDistance());
        state.observeCollision(false, 68.0, 500, false);
        assertEquals(0, state.observeCollision(true, 67.0, 600, false).fallDamageDistance());
    }

    @Test
    void secondCollisionAfterLargeDropDealsOnlyExcessOverThreshold() {
        var state = new RagdollState();
        state.activate();

        state.observeCollision(true, 70.0, 0, false);
        state.observeCollision(false, 70.0, 100, false);
        var impact = state.observeCollision(true, 66.0, 200, false);

        assertEquals(4.5, impact.fallDamageDistance());
    }

    @Test
    void elytraSuppressesFirstAndLaterRagdollImpactDamage() {
        var state = new RagdollState();
        state.activate();

        assertEquals(0, state.observeCollision(true, 70.0, 0, true).fallDamageDistance());
        state.observeCollision(false, 70.0, 100, true);
        assertEquals(0, state.observeCollision(true, 60.0, 200, true).fallDamageDistance());
    }

    @Test
    void recoveryTimerRestartsOnNewCollisionButNotSustainedContact() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        state.observeCollision(false, 0, 0, false);
        assertFalse(state.tick(500_000_000L, second));
        state.observeCollision(true, 0, 600_000_000L, false);
        assertFalse(state.tick(1_500_000_000L, second));
        state.observeCollision(true, 0, 1_500_000_000L, false);
        assertFalse(state.tick(1_599_999_999L, second));
        assertTrue(state.tick(1_600_000_000L, second));
        assertFalse(state.isActive());
    }

    @Test
    void separatedCollisionRestartsRecoveryTimer() {
        var state = new RagdollState();
        state.activate();
        long second = 1_000_000_000L;

        state.observeCollision(false, 0, 0, false);
        state.observeCollision(true, 10, 100_000_000L, false);
        state.observeCollision(false, 10, 200_000_000L, false);
        state.observeCollision(true, 9, 700_000_000L, false);
        assertFalse(state.tick(1_699_999_999L, second));
        assertTrue(state.tick(1_700_000_000L, second));
    }

    @Test
    void legacyLandingDistanceIsZeroForElytra() {
        var state = new RagdollState();
        state.activate();
        state.addFallDistance(12);
        state.setElytraFlying(true);

        assertEquals(0, state.consumeLandingDamageDistance());
        assertFalse(state.isActive());
    }
}
