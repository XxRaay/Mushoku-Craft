package com.mushokucraft.client.render;

import com.mushokucraft.client.input.CombatInputHandler;
import com.mushokucraft.client.network.ClientPayloadHandler;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks active casts of nearby remote players on the client for 3D overhead incantation rendering
 * and synchronized player/item cast animations.
 */
public final class RemoteCastTracker {

    private static final Map<UUID, RemoteCast> REMOTE_CASTS = new ConcurrentHashMap<>();
    private static final Map<UUID, KeyframeAnimationPlayer> REMOTE_ANIMATIONS = new ConcurrentHashMap<>();

    private RemoteCastTracker() {
    }

    public static void update(UUID playerUuid, ResourceLocation spellId, int totalTicks, boolean active) {
        if (!active) {
            REMOTE_CASTS.remove(playerUuid);
            stopRemoteAnimation(playerUuid);
            return;
        }
        REMOTE_CASTS.put(playerUuid, new RemoteCast(spellId, Math.max(1, totalTicks), System.currentTimeMillis()));
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getPlayerByUUID(playerUuid) instanceof AbstractClientPlayer remote && remote != mc.player) {
            ClientPayloadHandler.triggerHeldBookCastAnimation(remote);
            startOrRestartRemoteAnimation(remote, spellId);
        }
    }

    public static void tick(Minecraft mc) {
        if (mc.level == null) {
            if (!REMOTE_CASTS.isEmpty() || !REMOTE_ANIMATIONS.isEmpty()) {
                clear();
            }
            return;
        }
        Iterator<Map.Entry<UUID, RemoteCast>> it = REMOTE_CASTS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, RemoteCast> entry = it.next();
            UUID uuid = entry.getKey();
            RemoteCast cast = entry.getValue();
            if (isExpired(cast)) {
                it.remove();
                stopRemoteAnimation(uuid);
                continue;
            }
            Player player = mc.level.getPlayerByUUID(uuid);
            if (player == null || player.isRemoved() || !player.isAlive()) {
                it.remove();
                stopRemoteAnimation(uuid);
                continue;
            }
            if (player instanceof AbstractClientPlayer remote && remote != mc.player) {
                KeyframeAnimationPlayer animPlayer = REMOTE_ANIMATIONS.get(uuid);
                if (animPlayer == null || !animPlayer.isActive()) {
                    startOrRestartRemoteAnimation(remote, cast.spellId());
                }
            }
        }
    }

    public static RemoteCast get(UUID playerUuid) {
        RemoteCast cast = REMOTE_CASTS.get(playerUuid);
        if (cast != null && isExpired(cast)) {
            REMOTE_CASTS.remove(playerUuid);
            stopRemoteAnimation(playerUuid);
            return null;
        }
        return cast;
    }

    public static boolean isRemotePlayerCastingWith(ItemStack renderedStack) {
        if (REMOTE_CASTS.isEmpty() || renderedStack == null || renderedStack.isEmpty()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return false;
        }
        for (UUID uuid : REMOTE_CASTS.keySet()) {
            if (get(uuid) == null) {
                continue;
            }
            Player player = mc.level.getPlayerByUUID(uuid);
            if (player != null && player != mc.player
                    && (renderedStack == player.getMainHandItem() || renderedStack == player.getOffhandItem())) {
                return true;
            }
        }
        return false;
    }

    public static void clear() {
        REMOTE_CASTS.clear();
        for (KeyframeAnimationPlayer anim : REMOTE_ANIMATIONS.values()) {
            if (anim != null) {
                anim.stop();
            }
        }
        REMOTE_ANIMATIONS.clear();
    }

    private static boolean isExpired(RemoteCast cast) {
        long elapsedMs = System.currentTimeMillis() - cast.startTimeMs();
        return elapsedMs > (cast.totalTicks() * 50L) + 4000L;
    }

    private static void startOrRestartRemoteAnimation(AbstractClientPlayer remote, ResourceLocation spellId) {
        KeyframeAnimationPlayer prev = REMOTE_ANIMATIONS.remove(remote.getUUID());
        if (prev != null) {
            prev.stop();
        }
        String animName = CombatInputHandler.resolveCastAnimation(remote, spellId, false);
        KeyframeAnimationPlayer started = CombatInputHandler.startPlayerAnimation(remote, animName);
        if (started != null) {
            REMOTE_ANIMATIONS.put(remote.getUUID(), started);
        }
    }

    private static void stopRemoteAnimation(UUID playerUuid) {
        KeyframeAnimationPlayer anim = REMOTE_ANIMATIONS.remove(playerUuid);
        if (anim != null) {
            anim.stop();
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            Player remote = mc.level.getPlayerByUUID(playerUuid);
            if (remote != null && remote != mc.player) {
                ClientPayloadHandler.stopHeldBookCastAnimation(remote);
            }
        }
    }

    public record RemoteCast(ResourceLocation spellId, int totalTicks, long startTimeMs) {
        public float getProgress() {
            float elapsedTicks = (System.currentTimeMillis() - startTimeMs) / 50.0f;
            return Math.max(0.0f, Math.min(1.0f, elapsedTicks / totalTicks));
        }
    }
}
