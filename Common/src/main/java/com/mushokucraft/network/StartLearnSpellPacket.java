package com.mushokucraft.network;

import com.mushokucraft.magic.LearningManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public record StartLearnSpellPacket(ResourceLocation spellId) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<StartLearnSpellPacket> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"mushokucraft", (String)"start_learn_spell"));
    public static final StreamCodec<FriendlyByteBuf, StartLearnSpellPacket> STREAM_CODEC = StreamCodec.composite((StreamCodec)ResourceLocation.STREAM_CODEC, StartLearnSpellPacket::spellId, StartLearnSpellPacket::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(net.minecraft.server.level.ServerPlayer player) {
        if (!hasBookForSpell(player, this.spellId())) {
            return;
        }
        com.mushokucraft.magic.LearningManager.startLearning(player, this.spellId());
    }

    private static boolean hasBookForSpell(ServerPlayer player, ResourceLocation spellId) {
        if (spellId == null) return false;
        String path = spellId.getPath();
        for (net.minecraft.world.InteractionHand hand : net.minecraft.world.InteractionHand.values()) {
            net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof com.mushokucraft.item.MagicBookItem book) {
                if (book.getSpellIds().contains(path)) {
                    return true;
                }
            }
            if (stack.getItem() instanceof com.mushokucraft.item.KingSpellScrollItem scroll) {
                if (spellId.equals(scroll.getSpellId())) {
                    return true;
                }
            }
        }
        return false;
    }
}


