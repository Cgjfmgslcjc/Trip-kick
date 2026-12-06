package dev.tripkick.paper;

import dev.tripkick.common.PlayerMotion;
import dev.tripkick.common.RagdollState;
import dev.tripkick.common.TripKickConfig;
import dev.tripkick.common.TripKickEngine;
import dev.tripkick.common.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Paper adapter for the shared TripKick gameplay rules.
 *
 * Paper does not load Fabric/NeoForge mod entrypoints. This plugin mirrors the
 * server-authoritative gameplay and speaks the same custom-payload wire format
 * as the client mod.
 */
public final class TripKickPaperPlugin extends JavaPlugin implements Listener {
    private static final String LEG_INPUT = "tripkick:leg_input";
    private static final String RAGDOLL_SYNC = "tripkick:ragdoll_sync";
    private static final String CLOSE_INVENTORY = "tripkick:close_inventory";
    private static final String SERVER_HELLO = "tripkick:server_hello";
    private static final String RAGDOLL_TEST = "tripkick:ragdoll_test";

    private static final TripKickConfig CONFIG = TripKickConfig.DEFAULT;
    private final TripKickEngine engine = new TripKickEngine(CONFIG);
    private final Map<UUID, Boolean> extendedLeg = new HashMap<>();
    private final Map<UUID, RagdollState> ragdolls = new HashMap<>();
    private final Map<UUID, MotionSample> samples = new HashMap<>();
    private final Set<UUID> paperClients = new HashSet<>();

    @Override
    public void onEnable() {
        var messenger = getServer().getMessenger();
        messenger.registerIncomingPluginChannel(this, LEG_INPUT, this::onPluginMessage);
        messenger.registerIncomingPluginChannel(this, RAGDOLL_TEST, this::onPluginMessage);
        messenger.registerOutgoingPluginChannel(this, RAGDOLL_SYNC);
        messenger.registerOutgoingPluginChannel(this, CLOSE_INVENTORY);
        messenger.registerOutgoingPluginChannel(this, SERVER_HELLO);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::tick, 1L, 1L);
        getLogger().info("TripKick Paper adapter enabled (wire protocol v1).");
    }

    @Override
    public void onDisable() {
        var messenger = getServer().getMessenger();
        messenger.unregisterIncomingPluginChannel(this);
        messenger.unregisterOutgoingPluginChannel(this);
        extendedLeg.clear();
        ragdolls.clear();
        samples.clear();
        paperClients.clear();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        // Delay the hello until the client has completed its play-channel setup.
        getServer().getScheduler().runTaskLater(this, () -> {
            if (!player.isOnline()) return;
            sendVarInt(player, SERVER_HELLO, 1);
        }, 10L);
        samples.put(player.getUniqueId(), sample(player));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        extendedLeg.remove(id);
        ragdolls.remove(id);
        samples.remove(id);
        paperClients.remove(id);
        engine.forgetPlayer(id);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && event.getFinalDamage() > 0) {
            sendEmpty(player, CLOSE_INVENTORY);
        }
    }

    private void onPluginMessage(String channel, Player player, byte[] message) {
        if (LEG_INPUT.equals(channel) && message.length == 1) {
            extendedLeg.put(player.getUniqueId(), message[0] != 0);
            paperClients.add(player.getUniqueId());
            return;
        }
        if (RAGDOLL_TEST.equals(channel) && message.length == 0) {
            startSelfRagdollTest(player);
        }
    }

    private void tick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            tickRagdoll(player);
            if (!player.isValid() || player.isDead() || !extendedLeg.getOrDefault(player.getUniqueId(), false)) {
                continue;
            }
            for (Player target : player.getWorld().getPlayers()) {
                if (target.equals(player) || target.isDead() || !target.isValid()) continue;
                var hit = engine.tryHit(player.getUniqueId(), target.getUniqueId(),
                        motion(player), motion(target), true, System.nanoTime());
                if (hit.isEmpty()) continue;

                var result = hit.get();
                RagdollState state = ragdolls.computeIfAbsent(target.getUniqueId(), ignored -> new RagdollState());
                state.activate();
                state.setBodyYaw(target.getLocation().getYaw());
                Vector impulse = new Vector(result.impulse().x(), result.impulse().y(), result.impulse().z());
                target.setVelocity(target.getVelocity().add(impulse));
                broadcast(target, true, result.impulse());
                break;
            }
        }
    }


    private void startSelfRagdollTest(Player player) {
        if (!player.isValid() || player.isDead()) return;
        UUID id = player.getUniqueId();
        RagdollState state = ragdolls.computeIfAbsent(id, ignored -> new RagdollState());
        state.activate();
        state.setBodyYaw(player.getLocation().getYaw());
        state.setSuppressCollisionDamage(true);
        long nowNanos = System.nanoTime();
        state.holdRecoveryUntil(nowNanos + 2_500_000_000L);
        Vec3 impulse = new Vec3(0, 0.28, 0);
        player.setVelocity(player.getVelocity().add(new Vector(0, impulse.y(), 0)));
        broadcast(player, true, impulse);
    }

    private void tickRagdoll(Player player) {
        UUID id = player.getUniqueId();
        RagdollState state = ragdolls.get(id);
        MotionSample previous = samples.put(id, sample(player));
        if (state == null || !state.isActive()) return;

        boolean gliding = player.isGliding();
        state.setElytraFlying(gliding);
        boolean collision = detectCollision(previous, samples.get(id), player)
                || (!state.hasCollided() && player.isOnGround());
        var impact = state.observeCollision(collision, player.getLocation().getY(),
                System.nanoTime(), gliding);
        if (impact.fallDamageDistance() > 0 && !gliding && !player.isDead()) {
            double damage = Math.max(1.0, impact.fallDamageDistance() - 3.0);
            player.damage(damage, DamageSource.builder(DamageType.FALL).build());
        }

        if (!gliding) player.setFallDistance(0.0f);
        if (state.tick(System.nanoTime(), CONFIG.recoveryNanos())) {
            broadcast(player, false, Vec3.ZERO);
            ragdolls.remove(id);
        } else {
            broadcast(player, true, Vec3.ZERO);
        }
    }

    private boolean detectCollision(MotionSample previous, MotionSample current, Player player) {
        if (previous == null || !previous.position().getWorld().equals(current.position().getWorld())) {
            return player.isOnGround();
        }
        double dx = current.position().getX() - previous.position().getX();
        double dz = current.position().getZ() - previous.position().getZ();
        double dy = current.position().getY() - previous.position().getY();
        Vector before = previous.velocity();
        Vector after = current.velocity();

        boolean landed = !previous.onGround() && player.isOnGround();
        boolean horizontalImpact = before.getX() * before.getX() + before.getZ() * before.getZ() > 0.04
                && after.getX() * after.getX() + after.getZ() * after.getZ()
                < (before.getX() * before.getX() + before.getZ() * before.getZ()) * 0.30
                && dx * dx + dz * dz < 0.012;
        boolean ceilingImpact = before.getY() > 0.12 && after.getY() <= 0.01
                && Math.abs(dy) < 0.05 && !player.isOnGround();
        return landed || horizontalImpact || ceilingImpact;
    }

    private MotionSample sample(Player player) {
        return new MotionSample(player.getLocation().clone(), player.getVelocity().clone(), player.isOnGround());
    }

    private PlayerMotion motion(Player player) {
        Location location = player.getLocation();
        Vector look = location.getDirection();
        return new PlayerMotion(new Vec3(location.getX(), location.getY(), location.getZ()),
                new Vec3(look.getX(), look.getY(), look.getZ()));
    }

    private void broadcast(Player target, boolean active, Vec3 impulse) {
        Location location = target.getLocation();
        Vector velocity = target.getVelocity();
        byte[] payload = encodeRagdoll(target.getEntityId(), active,
                ragdolls.containsKey(target.getUniqueId())
                        ? ragdolls.get(target.getUniqueId()).bodyYaw() : location.getYaw(),
                impulse, new Vec3(velocity.getX(), velocity.getY(), velocity.getZ()));
        for (Player viewer : target.getWorld().getPlayers()) {
            if (viewer.getListeningPluginChannels().contains(RAGDOLL_SYNC)) {
                viewer.sendPluginMessage(this, RAGDOLL_SYNC, payload);
            }
        }
    }

    private void sendEmpty(Player player, String channel) {
        if (player.getListeningPluginChannels().contains(channel)) {
            player.sendPluginMessage(this, channel, new byte[0]);
        }
    }

    private void sendVarInt(Player player, String channel, int value) {
        if (player.getListeningPluginChannels().contains(channel)) {
            player.sendPluginMessage(this, channel, encodeVarInt(value));
        }
    }

    private static byte[] encodeRagdoll(int entityId, boolean active, float bodyYaw,
            Vec3 impulse, Vec3 velocity) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(64);
            DataOutputStream out = new DataOutputStream(bytes);
            writeVarInt(out, entityId);
            out.writeBoolean(active);
            out.writeFloat(bodyYaw);
            out.writeDouble(impulse.x());
            out.writeDouble(impulse.y());
            out.writeDouble(impulse.z());
            out.writeDouble(velocity.x());
            out.writeDouble(velocity.y());
            out.writeDouble(velocity.z());
            out.flush();
            return bytes.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static byte[] encodeVarInt(int value) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(5);
            DataOutputStream out = new DataOutputStream(bytes);
            writeVarInt(out, value);
            out.flush();
            return bytes.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & 0xFFFFFF80) != 0) {
            out.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.writeByte(value);
    }

    private record MotionSample(Location position, Vector velocity, boolean onGround) {}
}
