package com.mushokucraft.network;

import com.mushokucraft.crafting.ModularAnvilMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record StartForgingPacket(String formId, String customName) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<StartForgingPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("mushokucraft", "start_forging"));

    public static final StreamCodec<FriendlyByteBuf, StartForgingPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, StartForgingPacket::formId,
            ByteBufCodecs.STRING_UTF8, StartForgingPacket::customName,
            StartForgingPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(ServerPlayer player) {
        if (player.containerMenu instanceof ModularAnvilMenu menu) {
            menu.serverStartForging(player, this.formId, this.customName);
        }
    }
}
