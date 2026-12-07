package com.mushokucraft.network;

import com.mushokucraft.MushokuCraftCommon;
import com.mushokucraft.alchemy.cauldron.ActiveCauldronData;
import com.mushokucraft.alchemy.cauldron.CauldronAlchemySavedData;
import dev.architectury.networking.NetworkManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public record FailBrewingPacket(
        BlockPos pos,
        boolean exploded
) implements CustomPacketPayload {
    public static final Type<FailBrewingPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MushokuCraftCommon.MOD_ID, "fail_brewing"));

    public static final StreamCodec<ByteBuf, FailBrewingPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, FailBrewingPacket::pos,
            ByteBufCodecs.BOOL, FailBrewingPacket::exploded,
            FailBrewingPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handleServer(ServerPlayer player) {
        if (player.distanceToSqr(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0) {
            return;
        }

        ServerLevel level = player.serverLevel();
        if (!level.getBlockState(this.pos).is(net.minecraft.world.level.block.Blocks.WATER_CAULDRON)) {
            return;
        }
        CauldronAlchemySavedData savedData = CauldronAlchemySavedData.get(level);
        ActiveCauldronData cauldron = savedData.get(this.pos);

        if (cauldron == null || cauldron.isRuined() || cauldron.isBrewed() || cauldron.getIngredients().isEmpty()) return;

        boolean canExplode = false;
        if (this.exploded) {
            com.mushokucraft.alchemy.plant.HeatLevel currentHeat =
                    com.mushokucraft.alchemy.plant.HeatLevel.fromBlockState(level.getBlockState(this.pos.below()));
            if (currentHeat == com.mushokucraft.alchemy.plant.HeatLevel.LAVA) {
                long seed = level.getSeed();
                for (ResourceLocation plantId : cauldron.getIngredients()) {
                    com.mushokucraft.alchemy.plant.AlchemyPlant plant = com.mushokucraft.alchemy.plant.AlchemyPlants.getById(plantId);
                    if (plant != null && com.mushokucraft.alchemy.plant.WorldSeedAlchemyGenerator.getProperties(seed, plant).isExplosive()) {
                        canExplode = true;
                        break;
                    }
                }
            }
        }

        if (this.exploded && canExplode) {
            savedData.remove(this.pos);
            level.explode(null, this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5, 2.8f, Level.ExplosionInteraction.BLOCK);

            SyncCauldronStatePacket syncPacket = new SyncCauldronStatePacket(this.pos, false, false, 0, true, java.util.Collections.emptyList());
            for (ServerPlayer p : level.players()) {
                if (p.distanceToSqr(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) < 4096.0) {
                    NetworkManager.sendToPlayer(p, syncPacket);
                }
            }

            player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.exploded").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
        } else {
            cauldron.setRuined(true);
            savedData.setDirty();

            SyncCauldronStatePacket syncPacket = new SyncCauldronStatePacket(this.pos, true, false, 0x333333, false, java.util.Collections.emptyList());
            for (ServerPlayer p : level.players()) {
                if (p.distanceToSqr(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) < 4096.0) {
                    NetworkManager.sendToPlayer(p, syncPacket);
                }
            }

            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.pos.getX() + 0.5, this.pos.getY() + 0.9, this.pos.getZ() + 0.5, 35, 0.3, 0.3, 0.3, 0.06);
            level.sendParticles(ParticleTypes.SQUID_INK, this.pos.getX() + 0.5, this.pos.getY() + 0.9, this.pos.getZ() + 0.5, 20, 0.2, 0.2, 0.2, 0.04);
            level.playSound(null, this.pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 0.7f);

            player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.ruined").withStyle(ChatFormatting.RED), false);
        }
    }
}
