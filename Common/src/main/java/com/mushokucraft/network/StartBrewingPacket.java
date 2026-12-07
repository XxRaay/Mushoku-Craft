package com.mushokucraft.network;

import com.mushokucraft.MushokuCraftCommon;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record StartBrewingPacket(
        BlockPos pos,
        int heatOrdinal,
        List<ResourceLocation> ingredients
) implements CustomPacketPayload {
    public static final Type<StartBrewingPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MushokuCraftCommon.MOD_ID, "start_brewing"));

    public static final StreamCodec<ByteBuf, StartBrewingPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, StartBrewingPacket::pos,
            ByteBufCodecs.VAR_INT, StartBrewingPacket::heatOrdinal,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), StartBrewingPacket::ingredients,
            StartBrewingPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
