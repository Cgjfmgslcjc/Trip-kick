package dev.tripkick.common;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import dev.tripkick.common.network.LegInputPayload;
import dev.tripkick.common.network.RagdollSyncPayload;
import dev.tripkick.common.network.CloseInventoryPayload;
import dev.tripkick.common.network.ServerHelloPayload;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;

/** Loaded only on a physical client through EnvExecutor. */
public final class TripKickClient {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(TripKick.MOD_ID, "main"));

    private static final KeyMapping EXTEND_LEG = new KeyMapping(
            "key.tripkick.extend_leg",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_K,
            CATEGORY
    );

    private static Boolean lastSentState;
    private static boolean paperServerBridge;

    private TripKickClient() {}

    public static void initialize() {
        KeyMappingRegistry.register(EXTEND_LEG);

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                CloseInventoryPayload.TYPE,
                CloseInventoryPayload.CODEC,
                (payload, context) -> context.queue(() -> {
                    if (net.minecraft.client.Minecraft.getInstance().screen instanceof InventoryScreen) {
                        net.minecraft.client.Minecraft.getInstance().setScreen(null);
                    }
                })
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                ServerHelloPayload.TYPE,
                ServerHelloPayload.CODEC,
                (payload, context) -> context.queue(() ->
                        paperServerBridge = payload.protocolVersion() == ServerHelloPayload.CURRENT_PROTOCOL)
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                RagdollSyncPayload.TYPE,
                RagdollSyncPayload.CODEC,
                (payload, context) -> context.queue(() -> {
                            net.minecraft.client.Minecraft minecraft =
                                    net.minecraft.client.Minecraft.getInstance();

                            ClientRagdollStates.apply(
                                    payload.entityId(),
                                    payload.active(),
                                    new Vec3(payload.impulseX(), payload.impulseY(), payload.impulseZ()),
                                    new Vec3(payload.velocityX(), payload.velocityY(), payload.velocityZ()),
                                    payload.bodyYaw()
                            );

                            if (minecraft.player != null
                                    && minecraft.player.getId() == payload.entityId()) {
                                if (payload.active()) {
                                    RagdollCameraController.start(minecraft.player, payload.bodyYaw());
                                } else {
                                    RagdollCameraController.stop(minecraft.player);
                                }
                            }
                        })
        );

        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            if (minecraft.player == null) {
                lastSentState = null;
                paperServerBridge = false;
                RagdollCameraController.stop(null);
                ClientRagdollStates.clear();
                return;
            }

            boolean extended = EXTEND_LEG.isDown();
            if (lastSentState == null || lastSentState != extended) {
                if (NetworkManager.canServerReceive(LegInputPayload.TYPE) || paperServerBridge) {
                    NetworkManager.sendToServer(new LegInputPayload(extended));
                    lastSentState = extended;
                }
            }
        });
    }
}
