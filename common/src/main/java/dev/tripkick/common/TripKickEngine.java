package dev.tripkick.common;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Loader-independent decision engine. A server adapter should call this while
 * a player's leg is extended and provide server-authoritative motion snapshots.
 */
public final class TripKickEngine {
    public enum HitType {
        TRIP,
        REAR_KICK
    }

    public record Hit(UUID attackerId, UUID targetId, HitType type, Vec3 impulse) {}

    private final TripKickConfig config;
    private final Map<UUID, Long> nextAllowedAttack = new HashMap<>();

    public TripKickEngine(TripKickConfig config) {
        this.config = config;
    }

    public Optional<Hit> tryHit(
            UUID attackerId,
            UUID targetId,
            PlayerMotion attacker,
            PlayerMotion target,
            boolean legExtended,
            long nowNanos
    ) {
        if (!legExtended || attackerId.equals(targetId)) {
            return Optional.empty();
        }
        if (nowNanos < nextAllowedAttack.getOrDefault(attackerId, Long.MIN_VALUE)) {
            return Optional.empty();
        }

        Hit hit;
        if (TripKickRules.canRearKick(attacker, target, config)) {
            hit = new Hit(attackerId, targetId, HitType.REAR_KICK,
                    TripKickRules.rearKickImpulse(target, config));
        } else if (TripKickRules.canTrip(attacker, target, config)) {
            hit = new Hit(attackerId, targetId, HitType.TRIP,
                    TripKickRules.tripImpulse(attacker, config));
        } else {
            return Optional.empty();
        }

        nextAllowedAttack.put(attackerId, nowNanos + config.kickCooldownNanos());
        return Optional.of(hit);
    }

    public void forgetPlayer(UUID playerId) {
        nextAllowedAttack.remove(playerId);
    }
}
