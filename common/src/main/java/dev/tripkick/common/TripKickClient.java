package dev.tripkick.common;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import dev.tripkick.common.network.LegInputPayload;
import dev.tripkick.common.network.RagdollSyncPayload;
import net.minecraft.client.KeyMapping;

/** Loaded only on a physical client through EnvExecutor. */
public final class TripKickClient {
    private static final KeyMapping EXTEND_LEG = new KeyMapping(
            "key.tripkick.extend_leg",
            75,
            "key.categories.tripkick"
    );

    private static Boolean lastSentState;

    private TripKickClient() {}

    public static void initialize() {
        KeyMappingRegistry.register(EXTEND_LEG);

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                RagdollSyncPayload.TYPE,
                RagdollSyncPayload.CODEC,
                (payload, context) -> context.queue(() ->
                        ClientRagdollStates.apply(
                                payload.entityId(),
                                payload.active(),
                                new Vec3(payload.impulseX(), payload.impulseY(), payload.impulseZ())
                        ))
        );

        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            if (minecraft.player == null) {
                lastSentState = null;
                ClientRagdollStates.clear();
                return;
            }

            boolean extended = EXTEND_LEG.isDown();
            if (lastSentState == null || lastSentState != extended) {
                if (NetworkManager.canServerReceive(LegInputPayload.TYPE)) {
                    NetworkManager.sendToServer(new LegInputPayload(extended));
                    lastSentState = extended;
                }
            }
        });
    }
}
