package dev.tripkick.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TripKickRulesTest {
    private final TripKickConfig config = TripKickConfig.DEFAULT;

    @Test
    void tripsTargetInFrontInsideLane() {
        var kicker = new PlayerMotion(new Vec3(0, 0, 0), new Vec3(0, 0, 1));
        var target = new PlayerMotion(new Vec3(0.2, 0, 1), new Vec3(0, 0, -1));
        assertTrue(TripKickRules.canTrip(kicker, target, config));
    }

    @Test
    void doesNotTripTargetBehind() {
        var kicker = new PlayerMotion(new Vec3(0, 0, 0), new Vec3(0, 0, 1));
        var target = new PlayerMotion(new Vec3(0, 0, -1), new Vec3(0, 0, 1));
        assertFalse(TripKickRules.canTrip(kicker, target, config));
    }

    @Test
    void hitChecksRejectTargetsAtDifferentVerticalLevels() {
        var kicker = new PlayerMotion(new Vec3(0, 0, 0), new Vec3(0, 0, 1));
        var elevatedTarget = new PlayerMotion(new Vec3(0, 3, 1), new Vec3(0, 0, 1));
        assertFalse(TripKickRules.canTrip(kicker, elevatedTarget, config));
        assertFalse(TripKickRules.canRearKick(kicker, elevatedTarget, config));
    }

    @Test
    void rearKickRequiresAttackerBehindTargetAndBothFacingForward() {
        var attacker = new PlayerMotion(new Vec3(0, 0, 0), new Vec3(0, 0, 1));
        var targetFacingAway = new PlayerMotion(new Vec3(0, 0, 1), new Vec3(0, 0, 1));
        var targetFacingAttacker = new PlayerMotion(new Vec3(0, 0, 1), new Vec3(0, 0, -1));

        assertTrue(TripKickRules.canRearKick(attacker, targetFacingAway, config));
        assertFalse(TripKickRules.canRearKick(attacker, targetFacingAttacker, config));
    }

    @Test
    void rearKickImpulseFollowsTargetsForwardDirection() {
        var target = new PlayerMotion(new Vec3(0, 0, 1), new Vec3(1, 0, 0));
        Vec3 impulse = TripKickRules.rearKickImpulse(target, config);
        assertTrue(impulse.x() > 0);
        assertEquals(0, impulse.z());
        assertEquals(config.upwardImpulse(), impulse.y());
    }
}
