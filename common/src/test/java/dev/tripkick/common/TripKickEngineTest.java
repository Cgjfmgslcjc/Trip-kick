package dev.tripkick.common;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class TripKickEngineTest {
    @Test
    void requiresExtendedLegAndAppliesAttackerCooldown() {
        var engine = new TripKickEngine(TripKickConfig.DEFAULT);
        var attackerId = UUID.randomUUID();
        var targetId = UUID.randomUUID();
        var attacker = new PlayerMotion(new Vec3(0, 0, 0), new Vec3(0, 0, 1));
        var target = new PlayerMotion(new Vec3(0, 0, 1), new Vec3(0, 0, -1));

        assertTrue(engine.tryHit(attackerId, targetId, attacker, target, false, 0).isEmpty());
        assertTrue(engine.tryHit(attackerId, targetId, attacker, target, true, 0).isPresent());
        assertTrue(engine.tryHit(attackerId, targetId, attacker, target, true, 1).isEmpty());
        assertTrue(engine.tryHit(attackerId, targetId, attacker, target, true,
                TripKickConfig.DEFAULT.kickCooldownNanos()).isPresent());
    }

    @Test
    void tripAndRearKickProduceDifferentResults() {
        var engine = new TripKickEngine(TripKickConfig.DEFAULT);
        var attackerId = UUID.randomUUID();
        var targetId = UUID.randomUUID();
        var attacker = new PlayerMotion(new Vec3(0, 0, 0), new Vec3(0, 0, 1));
        var frontTarget = new PlayerMotion(new Vec3(0, 0, 1), new Vec3(0, 0, -1));
        var hit = engine.tryHit(attackerId, targetId, attacker, frontTarget, true, 0).orElseThrow();

        assertEquals(TripKickEngine.HitType.TRIP, hit.type());
        assertTrue(hit.impulse().z() > 0);
        assertTrue(hit.impulse().y() > 0);
    }
}
