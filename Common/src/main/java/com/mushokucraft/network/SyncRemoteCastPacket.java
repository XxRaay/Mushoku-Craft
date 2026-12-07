package com.mushokucraft.network;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import dev.architectury.networking.NetworkManager;

import java.util.UUID;

/**
 * Broadcasts a player's active spell cast / learning incantation to nearby clients
 * so overhead incantation text can be rendered above their head in 3D world space.
 */
public record SyncRemoteCastPacket(UUID playerUuid, ResourceLocation spellId, int totalTicks, boolean active) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncRemoteCastPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("mushokucraft", "sync_remote_cast"));

    public static final StreamCodec<FriendlyByteBuf, SyncRemoteCastPacket> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, SyncRemoteCastPacket::playerUuid,
            ResourceLocation.STREAM_CODEC, SyncRemoteCastPacket::spellId,
            ByteBufCodecs.VAR_INT, SyncRemoteCastPacket::totalTicks,
            ByteBufCodecs.BOOL, SyncRemoteCastPacket::active,
            SyncRemoteCastPacket::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void broadcastAround(ServerPlayer caster, ResourceLocation spellId, int totalTicks, boolean active) {
        if (!(caster.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        SyncRemoteCastPacket packet = new SyncRemoteCastPacket(caster.getUUID(), spellId, totalTicks, active);
        double maxDistSqr = active ? 48.0 * 48.0 : 96.0 * 96.0;
        for (ServerPlayer nearby : serverLevel.players()) {
            if (nearby != caster && nearby.distanceToSqr(caster) <= maxDistSqr) {
                NetworkManager.sendToPlayer(nearby, packet);
            }
        }
    }
}
