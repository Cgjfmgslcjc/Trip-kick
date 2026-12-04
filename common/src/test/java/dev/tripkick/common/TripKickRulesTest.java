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
    void rearKickRequiresTargetBehind() {
        var kicker = new PlayerMotion(new Vec3(0, 0, 0), new Vec3(0, 0, 1));
        var behind = new PlayerMotion(new Vec3(0, 0, -1), new Vec3(0, 0, 1));
        var ahead = new PlayerMotion(new Vec3(0, 0, 1), new Vec3(0, 0, -1));
        assertTrue(TripKickRules.canRearKick(kicker, behind, config));
        assertFalse(TripKickRules.canRearKick(kicker, ahead, config));
    }

    @Test
    void rearKickImpulsePointsForward() {
        var kicker = new PlayerMotion(new Vec3(0, 0, 0), new Vec3(0, 0, 1));
        Vec3 impulse = TripKickRules.rearKickImpulse(kicker, config);
        assertTrue(impulse.z() > 0);
        assertEquals(config.upwardImpulse(), impulse.y());
    }
}
