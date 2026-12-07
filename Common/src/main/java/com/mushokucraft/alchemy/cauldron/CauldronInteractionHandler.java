package com.mushokucraft.alchemy.cauldron;

import com.mushokucraft.alchemy.plant.AlchemyPlant;
import com.mushokucraft.alchemy.plant.AlchemyPlants;
import com.mushokucraft.alchemy.plant.HeatLevel;
import com.mushokucraft.alchemy.plant.PlantAlchemyProperties;
import com.mushokucraft.alchemy.plant.PlantTrait;
import com.mushokucraft.alchemy.plant.WorldSeedAlchemyGenerator;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.network.StartBrewingPacket;
import com.mushokucraft.network.SyncCauldronStatePacket;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.networking.NetworkManager;
import java.util.Collections;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

public class CauldronInteractionHandler {

    private static void broadcastCauldronState(ServerLevel sl, BlockPos pos, ActiveCauldronData data, boolean remove) {
        SyncCauldronStatePacket sync = remove || data == null
                ? new SyncCauldronStatePacket(pos, false, false, 0, true, Collections.emptyList())
                : new SyncCauldronStatePacket(pos, data.isRuined(), data.isBrewed(), data.getColor(), false, data.getIngredients());
        for (ServerPlayer sp : sl.players()) {
            if (sp.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 4096.0) {
                NetworkManager.sendToPlayer(sp, sync);
            }
        }
    }

    private static int computeBlendedColor(ServerLevel sl, List<ResourceLocation> ingredients) {
        if (ingredients.isEmpty()) return 0x3366CC;
        long seed = sl.getSeed();
        int r = 0, g = 0, b = 0, count = 0;
        for (ResourceLocation id : ingredients) {
            AlchemyPlant p = AlchemyPlants.getById(id);
            if (p != null) {
                int col = WorldSeedAlchemyGenerator.getProperties(seed, p).getLiquidColor();
                r += (col >> 16) & 0xFF;
                g += (col >> 8) & 0xFF;
                b += col & 0xFF;
                count++;
            }
        }
        return count == 0 ? 0x3366CC : ((r / count) << 16) | ((g / count) << 8) | (b / count);
    }

    public static void syncNearbyToPlayer(ServerPlayer player) {
        ServerLevel sl = player.serverLevel();
        CauldronAlchemySavedData savedData = CauldronAlchemySavedData.get(sl);
        for (ActiveCauldronData data : savedData.getAll().values()) {
            BlockPos pos = data.getPos();
            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 4096.0) {
                NetworkManager.sendToPlayer(player, new SyncCauldronStatePacket(
                        pos, data.isRuined(), data.isBrewed(), data.getColor(), false, data.getIngredients()));
            }
        }
    }

    public static void register() {
        PlayerEvent.PLAYER_JOIN.register(CauldronInteractionHandler::syncNearbyToPlayer);
        PlayerEvent.CHANGE_DIMENSION.register((player, oldLevel, newLevel) -> syncNearbyToPlayer(player));

        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (!level.isClientSide() && level instanceof ServerLevel sl
                    && (state.is(Blocks.WATER_CAULDRON) || state.is(Blocks.CAULDRON))) {
                CauldronAlchemySavedData savedData = CauldronAlchemySavedData.get(sl);
                if (savedData.has(pos)) {
                    savedData.remove(pos);
                    broadcastCauldronState(sl, pos, null, true);
                }
            }
            return EventResult.pass();
        });

        BlockEvent.PLACE.register((level, pos, state, placer) -> {
            if (!level.isClientSide() && level instanceof ServerLevel sl
                    && (state.is(Blocks.CAULDRON) || state.is(Blocks.WATER_CAULDRON))) {
                CauldronAlchemySavedData savedData = CauldronAlchemySavedData.get(sl);
                if (savedData.has(pos)) {
                    savedData.remove(pos);
                    broadcastCauldronState(sl, pos, null, true);
                }
            }
            return EventResult.pass();
        });

        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, direction) -> {
            if (hand != InteractionHand.MAIN_HAND) {
                return EventResult.pass();
            }

            Level level = player.level();
            BlockState state = level.getBlockState(pos);

            boolean isWaterCauldron = state.is(Blocks.WATER_CAULDRON);
            boolean isPlainCauldron = state.is(Blocks.CAULDRON);

            if (!isWaterCauldron && !isPlainCauldron) {
                return EventResult.pass();
            }

            ItemStack held = player.getItemInHand(hand);

            // 1. Cleaning out with an empty bucket (Items.BUCKET)
            if (held.is(Items.BUCKET)) {
                if (!level.isClientSide()) {
                    ServerLevel sl = (ServerLevel) level;
                    CauldronAlchemySavedData savedData = CauldronAlchemySavedData.get(sl);
                    if (savedData.has(pos) || isWaterCauldron) {
                        savedData.remove(pos);
                        level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), 3);
                        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);

                        // Broadcast clear packet
                        broadcastCauldronState(sl, pos, null, true);

                        player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.cleaned").withStyle(ChatFormatting.YELLOW), true);
                        return EventResult.interruptTrue();
                    }
                } else {
                    return EventResult.interruptTrue();
                }
            }

            // Only water cauldrons can hold active alchemy; clear any stale data on plain empty cauldrons
            if (!isWaterCauldron) {
                if (!level.isClientSide() && level instanceof ServerLevel sl) {
                    CauldronAlchemySavedData savedData = CauldronAlchemySavedData.get(sl);
                    if (savedData.has(pos)) {
                        savedData.remove(pos);
                        broadcastCauldronState(sl, pos, null, true);
                    }
                }
                return EventResult.pass();
            }

            if (level.isClientSide()) {
                // If holding a plant or bottle or empty hand on water cauldron with brewing, pass so client gets interaction
                return EventResult.pass();
            }

            ServerLevel sl = (ServerLevel) level;
            CauldronAlchemySavedData savedData = CauldronAlchemySavedData.get(sl);
            ActiveCauldronData cauldron = savedData.get(pos);

            // 2. Ruined cauldron interaction
            if (cauldron != null && cauldron.isRuined()) {
                player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.is_ruined_hint").withStyle(ChatFormatting.RED), true);
                level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 0.8f);
                return EventResult.interruptTrue();
            }

            // 2.5. Prevent refilling an active/brewed cauldron with water bucket or water bottle (anti-dupe)
            if (cauldron != null && (cauldron.isBrewed() || !cauldron.getIngredients().isEmpty())
                    && (held.is(Items.WATER_BUCKET) || held.is(Items.POTION))) {
                player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.cannot_refill").withStyle(ChatFormatting.YELLOW), true);
                return EventResult.interruptTrue();
            }

            // 3. Bottling ready elixir with a Glass Bottle
            if (held.is(Items.GLASS_BOTTLE)) {
                if (cauldron != null && cauldron.isBrewed()) {
                    ItemStack elixir = cauldron.getFinishedElixir().copy();
                    if (elixir.isEmpty()) {
                        elixir = com.mushokucraft.item.CustomElixirItem.create(java.util.Collections.emptyList(), java.util.Collections.emptyList(), false);
                    }
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    if (held.isEmpty()) {
                        player.setItemInHand(hand, elixir);
                    } else if (!player.getInventory().add(elixir)) {
                        player.drop(elixir, false);
                    }

                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0f, 1.0f);
                    player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.bottled").withStyle(ChatFormatting.GREEN), true);

                    int currentLevel = state.getValue(LayeredCauldronBlock.LEVEL);
                    if (currentLevel <= 1) {
                        savedData.remove(pos);
                        level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), 3);
                        broadcastCauldronState(sl, pos, null, true);
                    } else {
                        level.setBlock(pos, state.setValue(LayeredCauldronBlock.LEVEL, currentLevel - 1), 3);
                    }
                    return EventResult.interruptTrue();
                } else if (cauldron != null && !cauldron.getIngredients().isEmpty()) {
                    player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.not_brewed_yet").withStyle(ChatFormatting.YELLOW), true);
                    return EventResult.interruptTrue();
                }
            }

            // 4. Inserting flower / plant ingredients
            AlchemyPlant plant = AlchemyPlants.findByItem(held.getItem());
            if (plant != null) {
                if (cauldron != null && cauldron.isBrewed()) {
                    player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.already_brewed").withStyle(ChatFormatting.YELLOW), true);
                    return EventResult.interruptTrue();
                }

                ActiveCauldronData active = savedData.getOrCreate(pos);
                if (active.getIngredients().size() >= 3) {
                    player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.full_ingredients").withStyle(ChatFormatting.GOLD), true);
                    return EventResult.interruptTrue();
                }

                active.addIngredient(plant.getId());
                active.setColor(computeBlendedColor(sl, active.getIngredients()));
                savedData.setDirty();

                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }

                broadcastCauldronState(sl, pos, active, false);

                level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.7f, 1.2f);
                sl.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 12, 0.2, 0.1, 0.2, 0.1);

                // If player knows HEAT trait of this plant, show helpful heat match feedback
                HeatLevel currentHeat = HeatLevel.fromBlockState(level.getBlockState(pos.below()));
                PlayerMasteryData mastery = PlayerMasteryProvider.get(player);
                if (mastery != null && mastery.isTraitDiscovered(plant.getId(), PlantTrait.HEAT)) {
                    PlantAlchemyProperties props = WorldSeedAlchemyGenerator.getProperties(sl.getSeed(), plant);
                    boolean matches = props.getOptimalHeat() == currentHeat;
                    Component heatHint = matches
                            ? Component.translatable("message.mushokucraft.cauldron.heat_match_hint").withStyle(ChatFormatting.GREEN)
                            : Component.translatable("message.mushokucraft.cauldron.heat_mismatch_hint", props.getOptimalHeat().getDisplayName()).withStyle(ChatFormatting.GOLD);
                    player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.ingredient_added",
                            plant.getDisplayName(), active.getIngredients().size(), 3).withStyle(ChatFormatting.AQUA).append(" ").append(heatHint), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.ingredient_added",
                            plant.getDisplayName(), active.getIngredients().size(), 3).withStyle(ChatFormatting.AQUA), true);
                }
                return EventResult.interruptTrue();
            }

            // 5. Inspecting or Starting Brewing Minigame (empty hand or holding Herbalist Book)
            if (held.isEmpty() || held.is(com.mushokucraft.init.ModItems.HERBALIST_BOOK.get())) {
                if (cauldron != null && !cauldron.getIngredients().isEmpty() && !cauldron.isBrewed() && !cauldron.isRuined()) {
                    HeatLevel heat = HeatLevel.fromBlockState(level.getBlockState(pos.below()));

                    if (player.isShiftKeyDown()) {
                        player.displayClientMessage(Component.translatable(
                                "message.mushokucraft.cauldron.inspect",
                                cauldron.getIngredients().size(), 3, heat.getDisplayName()).withStyle(ChatFormatting.AQUA), true);
                        return EventResult.interruptTrue();
                    }

                    PlayerMasteryData mastery = PlayerMasteryProvider.get(player);
                    if (mastery != null && mastery.getMana() < 15.0f) {
                        player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.need_mana").withStyle(ChatFormatting.RED), true);
                        return EventResult.interruptTrue();
                    }

                    if (heat == HeatLevel.NONE) {
                        player.displayClientMessage(Component.translatable("message.mushokucraft.cauldron.no_heat").withStyle(ChatFormatting.GOLD), true);
                        return EventResult.interruptTrue();
                    }

                    if (player instanceof ServerPlayer sp) {
                        NetworkManager.sendToPlayer(sp, new StartBrewingPacket(pos, heat.ordinal(), cauldron.getIngredients()));
                    }
                    return EventResult.interruptTrue();
                }
            }

            return EventResult.pass();
        });
    }
}
