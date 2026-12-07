package com.mushokucraft.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncWaterGodDomePacket(
        boolean active,
        int charges,
        boolean isDomain,
        float radius,
        double centerX,
        double centerY,
        double centerZ
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncWaterGodDomePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("mushokucraft", "sync_water_god_dome"));

    public static final StreamCodec<FriendlyByteBuf, SyncWaterGodDomePacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeBoolean(packet.active());
                buf.writeInt(packet.charges());
                buf.writeBoolean(packet.isDomain());
                buf.writeFloat(packet.radius());
                buf.writeDouble(packet.centerX());
                buf.writeDouble(packet.centerY());
                buf.writeDouble(packet.centerZ());
            },
            buf -> new SyncWaterGodDomePacket(
                    buf.readBoolean(),
                    buf.readInt(),
                    buf.readBoolean(),
                    buf.readFloat(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
