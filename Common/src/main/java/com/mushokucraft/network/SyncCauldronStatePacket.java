package com.mushokucraft.network;

import com.mushokucraft.MushokuCraftCommon;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncCauldronStatePacket(
        BlockPos pos,
        boolean isRuined,
        boolean isBrewed,
        int color,
        boolean remove,
        List<ResourceLocation> ingredients
) implements CustomPacketPayload {
    public static final Type<SyncCauldronStatePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MushokuCraftCommon.MOD_ID, "sync_cauldron_state"));

    public static final StreamCodec<ByteBuf, SyncCauldronStatePacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SyncCauldronStatePacket::pos,
            ByteBufCodecs.BOOL, SyncCauldronStatePacket::isRuined,
            ByteBufCodecs.BOOL, SyncCauldronStatePacket::isBrewed,
            ByteBufCodecs.VAR_INT, SyncCauldronStatePacket::color,
            ByteBufCodecs.BOOL, SyncCauldronStatePacket::remove,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), SyncCauldronStatePacket::ingredients,
            SyncCauldronStatePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
