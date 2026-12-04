package dev.tripkick.common;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import dev.tripkick.common.network.LegInputPayload;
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

        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            if (minecraft.player == null) {
                lastSentState = null;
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
