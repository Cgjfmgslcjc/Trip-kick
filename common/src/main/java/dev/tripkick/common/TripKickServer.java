package dev.tripkick.common;

import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import dev.tripkick.common.network.RagdollSyncPayload;
import dev.tripkick.common.network.CloseInventoryPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative hit detection and ragdoll lifecycle. */
public final class TripKickServer {
    private static final TripKickConfig CONFIG = TripKickConfig.DEFAULT;
    private static final TripKickEngine ENGINE = new TripKickEngine(CONFIG);
    private static final Map<UUID, RagdollState> RAGDOLLS = new HashMap<>();
    private static final long SELF_TEST_HOLD_NANOS = 2_500_000_000L;
    private static boolean initialized;

    private TripKickServer() {}

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        // S2C payload type registration is required on a dedicated server.
        // On a physical client (including an integrated singleplayer server),
        // TripKickClient.registerReceiver already registers these payload types.
        // Registering them again here shares the same payload registry and crashes
        // with "Packet type ... is already registered".
        EnvExecutor.runInEnv(Env.SERVER, () -> () -> {
            NetworkManager.registerS2CPayloadType(RagdollSyncPayload.TYPE, RagdollSyncPayload.CODEC);
            NetworkManager.registerS2CPayloadType(CloseInventoryPayload.TYPE, CloseInventoryPayload.CODEC);
        });

        TickEvent.PLAYER_PRE.register(player -> {
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return;
            }

            tickRagdoll(serverPlayer);

            if (!serverPlayer.isAlive() || serverPlayer.isSpectator()
                    || !LegInputState.isExtended(serverPlayer.getUUID())) {
                return;
            }

            ServerLevel level = (ServerLevel) serverPlayer.level();
            for (ServerPlayer target : level.players()) {
                if (target == serverPlayer || !target.isAlive() || target.isSpectator()) {
                    continue;
                }

                var hit = ENGINE.tryHit(
                        serverPlayer.getUUID(),
                        target.getUUID(),
                        motion(serverPlayer),
                        motion(target),
                        true,
                        System.nanoTime()
                );

                if (hit.isEmpty()) {
                    continue;
                }

                var result = hit.get();
                RagdollState state = RAGDOLLS.computeIfAbsent(target.getUUID(), ignored -> new RagdollState());
                state.activate();
                state.setBodyYaw(target.yBodyRot);

                Vec3 impulse = result.impulse();
                if (impulse.lengthSquared() > 0) {
                    target.setDeltaMovement(target.getDeltaMovement().add(
                            impulse.x(), impulse.y(), impulse.z()));
                    target.hurtMarked = true;
                }

                broadcast(target, true, impulse);
                break;
            }
        });

        PlayerEvent.PLAYER_QUIT.register(player -> {
            LegInputState.forget(player.getUUID());
            RAGDOLLS.remove(player.getUUID());
            ENGINE.forgetPlayer(player.getUUID());
        });
    }

    /** Activate a harmless, server-authoritative ragdoll test on the requesting player. */
    public static void startSelfRagdollTest(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }

        RagdollState state = RAGDOLLS.computeIfAbsent(player.getUUID(), ignored -> new RagdollState());
        state.activate();
        state.setBodyYaw(player.yBodyRot);
        state.setSuppressCollisionDamage(true);
        long nowNanos = System.nanoTime();
        state.holdRecoveryUntil(nowNanos + SELF_TEST_HOLD_NANOS);

        // A small vertical impulse makes the pose transition visible without
        // turning this diagnostic key into an attack against another player.
        Vec3 impulse = new Vec3(0, 0.28, 0);
        player.setDeltaMovement(player.getDeltaMovement().add(impulse.x(), impulse.y(), impulse.z()));
        player.hurtMarked = true;
        broadcast(player, true, impulse);
    }

    private static void tickRagdoll(ServerPlayer player) {
        RagdollState state = RAGDOLLS.get(player.getUUID());
        if (state == null || !state.isActive()) {
            return;
        }

        boolean elytraFlying = player.isFallFlying();
        state.setElytraFlying(elytraFlying);
        boolean collision = player.horizontalCollision || player.verticalCollision;
        long nowNanos = System.nanoTime();

        RagdollState.CollisionImpact impact = state.observeCollision(
                collision, player.getY(), nowNanos, elytraFlying);
        if (impact.fallDamageDistance() > 0 && player.isAlive()) {
            player.causeFallDamage(
                    (float) impact.fallDamageDistance(),
                    1.0F,
                    player.damageSources().fall()
            );
        }

        // Ragdoll impacts own fall-damage settlement while active. Clear the
        // vanilla accumulator to prevent the same landing being charged twice.
        if (!elytraFlying) {
            player.resetFallDistance();
        }

        if (state.tick(nowNanos, CONFIG.recoveryNanos())) {
            broadcast(player, false, Vec3.ZERO);
            RAGDOLLS.remove(player.getUUID());
        } else {
            // Velocity samples drive remote joint pose springs; gameplay physics
            // remains entirely server-authoritative.
            broadcast(player, true, Vec3.ZERO);
        }
    }

    private static PlayerMotion motion(ServerPlayer player) {
        var position = player.position();
        var look = player.getLookAngle();
        return new PlayerMotion(
                new Vec3(position.x, position.y, position.z),
                new Vec3(look.x, look.y, look.z)
        );
    }

    private static void broadcast(ServerPlayer target, boolean active, Vec3 impulse) {
        var velocity = target.getDeltaMovement();
        RagdollState state = RAGDOLLS.get(target.getUUID());
        float bodyYaw = state == null ? target.yBodyRot : state.bodyYaw();
        var payload = new RagdollSyncPayload(
                target.getId(), active, bodyYaw,
                impulse.x(), impulse.y(), impulse.z(),
                velocity.x, velocity.y, velocity.z);
        NetworkManager.sendToPlayers(((ServerLevel) target.level()).players(), payload);
    }
}
