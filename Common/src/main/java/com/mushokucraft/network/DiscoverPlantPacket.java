package com.mushokucraft.network;

import com.mushokucraft.MushokuCraftCommon;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record DiscoverPlantPacket(ResourceLocation plantId, int traitsMask, int newTraitOrdinal) implements CustomPacketPayload {
    public static final Type<DiscoverPlantPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MushokuCraftCommon.MOD_ID, "discover_plant"));

    public static final StreamCodec<ByteBuf, DiscoverPlantPacket> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, DiscoverPlantPacket::plantId,
            ByteBufCodecs.VAR_INT, DiscoverPlantPacket::traitsMask,
            ByteBufCodecs.VAR_INT, DiscoverPlantPacket::newTraitOrdinal,
            DiscoverPlantPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
