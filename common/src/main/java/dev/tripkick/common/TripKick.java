package dev.tripkick.common;

import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import dev.tripkick.common.network.LegInputPayload;
import dev.tripkick.common.network.RagdollTestPayload;
import net.minecraft.server.level.ServerPlayer;

/** Shared entrypoint called by every supported loader. */
public final class TripKick {
    public static final String MOD_ID = "tripkick";
    public static final String MOD_NAME = "TripKick";

    private static boolean initialized;

    private TripKick() {}

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                LegInputPayload.TYPE,
                LegInputPayload.CODEC,
                (payload, context) -> {
                    if (!(context.getPlayer() instanceof ServerPlayer player)) {
                        return;
                    }
                    context.queue(() ->
                            LegInputState.set(player.getUUID(), payload.extended()));
                }
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                RagdollTestPayload.TYPE,
                RagdollTestPayload.CODEC,
                (payload, context) -> {
                    if (!(context.getPlayer() instanceof ServerPlayer player)) {
                        return;
                    }
                    context.queue(() -> TripKickServer.startSelfRagdollTest(player));
                }
        );

        PlayerEvent.PLAYER_QUIT.register(player ->
                LegInputState.forget(player.getUUID()));

        TripKickServer.initialize();
        EnvExecutor.runInEnv(Env.CLIENT, () -> TripKickClient::initialize);

        System.getLogger(MOD_NAME).log(System.Logger.Level.INFO,
                "TripKick shared gameplay core initialized");
    }
}
