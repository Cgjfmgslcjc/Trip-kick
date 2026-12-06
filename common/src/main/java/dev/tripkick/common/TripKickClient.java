package dev.tripkick.common;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import dev.tripkick.common.network.LegInputPayload;
import dev.tripkick.common.network.RagdollSyncPayload;
import dev.tripkick.common.network.CloseInventoryPayload;
import dev.tripkick.common.network.ServerHelloPayload;
import dev.tripkick.common.network.RagdollTestPayload;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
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

    private static final KeyMapping SELF_RAGDOLL_TEST = new KeyMapping(
            "key.tripkick.self_ragdoll_test",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_J,
            CATEGORY
    );

    private static Boolean lastSentState;
    private static boolean paperServerBridge;
    private static boolean warnedInputUnavailable;
    private static int inputHeartbeatTicks;

    private TripKickClient() {}

    public static void initialize() {
        KeyMappingRegistry.register(EXTEND_LEG);
        KeyMappingRegistry.register(SELF_RAGDOLL_TEST);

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
                warnedInputUnavailable = false;
                inputHeartbeatTicks = 0;
                RagdollCameraController.stop(null);
                ClientRagdollStates.clear();
                return;
            }

            if (SELF_RAGDOLL_TEST.consumeClick()) {
                if (NetworkManager.canServerReceive(RagdollTestPayload.TYPE) || paperServerBridge) {
                    NetworkManager.sendToServer(new RagdollTestPayload());
                    minecraft.player.displayClientMessage(
                            Component.literal("TripKick：已发送布娃娃测试请求"), true);
                } else {
                    minecraft.player.displayClientMessage(
                            Component.literal("TripKick：当前服务器未启用布娃娃测试通道"), true);
                }
            }

            boolean extended = EXTEND_LEG.isDown();
            inputHeartbeatTicks++;
            boolean inputAvailable =
                    NetworkManager.canServerReceive(LegInputPayload.TYPE) || paperServerBridge;

            if (inputAvailable) {
                boolean stateChanged = lastSentState == null || lastSentState != extended;
                if (stateChanged || (extended && inputHeartbeatTicks >= 10)) {
                    NetworkManager.sendToServer(new LegInputPayload(extended));
                    lastSentState = extended;
                    inputHeartbeatTicks = 0;
                    warnedInputUnavailable = false;
                    if (extended && stateChanged) {
                        minecraft.player.displayClientMessage(
                                Component.literal("TripKick：伸腿输入已发送"), true);
                    }
                }
            } else if (extended && !warnedInputUnavailable) {
                warnedInputUnavailable = true;
                minecraft.player.displayClientMessage(
                        Component.literal("TripKick：服务器未确认输入通道，请确认服务端已安装模组"), true);
            }
        });
    }
}
