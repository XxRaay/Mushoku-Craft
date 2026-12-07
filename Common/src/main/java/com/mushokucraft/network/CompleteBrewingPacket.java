package com.mushokucraft.network;

import com.mushokucraft.MushokuCraftCommon;
import com.mushokucraft.alchemy.cauldron.ActiveCauldronData;
import com.mushokucraft.alchemy.cauldron.CauldronAlchemySavedData;
import com.mushokucraft.alchemy.plant.AlchemyPlant;
import com.mushokucraft.alchemy.plant.AlchemyPlants;
import com.mushokucraft.alchemy.plant.PlantAlchemyProperties;
import com.mushokucraft.alchemy.plant.WorldSeedAlchemyGenerator;
import com.mushokucraft.alchemy.plant.PlantTrait;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.item.CustomElixirItem;
import dev.architectury.networking.NetworkManager;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.world.item.ItemStack;

public record CompleteBrewingPacket(
        BlockPos pos,
        float qualityScore
) implements CustomPacketPayload {
    public static final Type<CompleteBrewingPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MushokuCraftCommon.MOD_ID, "complete_brewing"));

    public static final StreamCodec<ByteBuf, CompleteBrewingPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CompleteBrewingPacket::pos,
            ByteBufCodecs.FLOAT, CompleteBrewingPacket::qualityScore,
            CompleteBrewingPacket::new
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

        if (cauldron == null || cauldron.isRuined() || cauldron.isBrewed() || cauldron.getIngredients().isEmpty()) {
            return;
        }

        float safeScore = Float.isFinite(this.qualityScore) ? Math.clamp(this.qualityScore, 0.0f, 1.0f) : 0.0f;

        long seed = level.getSeed();
        com.mushokucraft.alchemy.plant.HeatLevel currentHeat =
                com.mushokucraft.alchemy.plant.HeatLevel.fromBlockState(level.getBlockState(this.pos.below()));

        List<PlantAlchemyProperties> propsList = new ArrayList<>();
        List<Component> names = new ArrayList<>();
        int rSum = 0, gSum = 0, bSum = 0;
        int heatMatches = 0;

        for (ResourceLocation plantId : cauldron.getIngredients()) {
            AlchemyPlant plant = AlchemyPlants.getById(plantId);
            if (plant != null) {
                PlantAlchemyProperties props = WorldSeedAlchemyGenerator.getProperties(seed, plant);
                propsList.add(props);
                names.add(plant.getDisplayName());
                int col = props.getLiquidColor();
                rSum += (col >> 16) & 0xFF;
                gSum += (col >> 8) & 0xFF;
                bSum += col & 0xFF;
                if (props.getOptimalHeat() == currentHeat) {
                    heatMatches++;
                }
            }
        }

        boolean thermalResonance = !propsList.isEmpty() && heatMatches == propsList.size();
        float masterpieceThreshold = thermalResonance ? 0.80f : (heatMatches > 0 ? 0.85f : 0.92f);
        boolean masterpiece = safeScore >= masterpieceThreshold;

        ItemStack elixir = CustomElixirItem.create(propsList, names, currentHeat, safeScore);

        int fluidColor = propsList.isEmpty() ? 0x3366CC
                : ((rSum / propsList.size()) << 16) | ((gSum / propsList.size()) << 8) | (bSum / propsList.size());
        cauldron.setBrewed(true, elixir, fluidColor);
        savedData.setDirty();

        // Broadcast state to nearby players
        SyncCauldronStatePacket syncPacket = new SyncCauldronStatePacket(this.pos, false, true, fluidColor, false, cauldron.getIngredients());
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) < 4096.0) {
                NetworkManager.sendToPlayer(p, syncPacket);
            }
        }

        // Spectacular visual feedback
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.pos.getX() + 0.5, this.pos.getY() + 0.9, this.pos.getZ() + 0.5, 30, 0.3, 0.4, 0.3, 0.15);
        level.sendParticles(ParticleTypes.ENCHANT, this.pos.getX() + 0.5, this.pos.getY() + 0.9, this.pos.getZ() + 0.5, 25, 0.4, 0.4, 0.4, 0.2);
        level.playSound(null, this.pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.9f, 1.2f);

        if (masterpiece) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.masterpiece").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        } else if (thermalResonance) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.thermal_success").withStyle(ChatFormatting.AQUA), false);
        } else {
            player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.brewing_success").withStyle(ChatFormatting.GREEN), false);
        }

        // Trait discovery upon brewing: 85% chance on optimal heat, 50% otherwise; also auto-reveals HEAT when matched!
        PlayerMasteryData mastery = PlayerMasteryProvider.get(player);
        boolean masteryUpdated = false;
        if (mastery != null) {
            for (int i = 0; i < cauldron.getIngredients().size(); i++) {
                ResourceLocation plantId = cauldron.getIngredients().get(i);
                PlantAlchemyProperties props = i < propsList.size() ? propsList.get(i) : null;
                boolean matchedHeat = props != null && props.getOptimalHeat() == currentHeat;

                if (matchedHeat && mastery.studySpecificTrait(plantId, PlantTrait.HEAT)) {
                    masteryUpdated = true;
                    int updatedMask = mastery.getDiscoveredTraits(plantId);
                    NetworkManager.sendToPlayer(player, new DiscoverPlantPacket(plantId, updatedMask, PlantTrait.HEAT.ordinal()));
                    AlchemyPlant ap = AlchemyPlants.getById(plantId);
                    Component plantName = ap != null ? ap.getDisplayName() : Component.literal(plantId.getPath());
                    Component traitName = Component.translatable(PlantTrait.HEAT.getTranslationKey());
                    player.displayClientMessage(Component.translatable(
                            "message.mushokucraft.cauldron.brewing_trait_discovered",
                            plantName, traitName).withStyle(ChatFormatting.LIGHT_PURPLE), false);
                } else if (player.getRandom().nextFloat() < (matchedHeat ? 0.85f : 0.50f)) {
                    PlantTrait revealed = mastery.studyPlantTrait(plantId);
                    if (revealed != null) {
                        masteryUpdated = true;
                        int updatedMask = mastery.getDiscoveredTraits(plantId);
                        NetworkManager.sendToPlayer(player, new DiscoverPlantPacket(plantId, updatedMask, revealed.ordinal()));

                        AlchemyPlant ap = AlchemyPlants.getById(plantId);
                        Component plantName = ap != null ? ap.getDisplayName() : Component.literal(plantId.getPath());
                        Component traitName = Component.translatable(revealed.getTranslationKey());

                        player.displayClientMessage(Component.translatable(
                                "message.mushokucraft.cauldron.brewing_trait_discovered",
                                plantName, traitName).withStyle(ChatFormatting.LIGHT_PURPLE), false);
                    }
                }
            }
            if (masteryUpdated) {
                NetworkManager.sendToPlayer(player, new SyncFullMasteryPacket(mastery.serializeNBT(level.registryAccess())));
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.2, player.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
            }
        }
    }
}
