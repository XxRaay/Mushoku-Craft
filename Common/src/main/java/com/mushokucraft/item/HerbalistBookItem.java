package com.mushokucraft.item;

import com.mushokucraft.alchemy.plant.AlchemyPlant;
import com.mushokucraft.alchemy.plant.AlchemyPlants;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.network.DiscoverPlantPacket;
import com.mushokucraft.network.SyncFullMasteryPacket;
import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class HerbalistBookItem extends Item {

    public HerbalistBookItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;

        BlockState state = level.getBlockState(ctx.getClickedPos());
        AlchemyPlant plant = AlchemyPlants.findByBlockState(state);

        if (plant != null) {
            if (!level.isClientSide()) {
                PlayerMasteryData data = PlayerMasteryProvider.get(player);
                if (data != null) {
                    if (player.isShiftKeyDown() || data.isPlantFullyDiscovered(plant.getId())) {
                        player.displayClientMessage(Component.translatable("message.mushokucraft.plant_fully_known", plant.getDisplayName()), true);
                        level.playSound(null, ctx.getClickedPos(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1.0f);
                        return InteractionResult.sidedSuccess(false);
                    }

                    if (player.getCooldowns().isOnCooldown(this)) {
                        return InteractionResult.FAIL;
                    }

                    com.mushokucraft.alchemy.plant.PlantTrait newlyRevealed = data.studyPlantTrait(plant.getId());
                    if (newlyRevealed != null) {
                        player.getCooldowns().addCooldown(this, 20);
                        // Press/harvest the flower specimen so a single flower cannot be farmed infinitely
                        if (!player.getAbilities().instabuild) {
                            level.destroyBlock(ctx.getClickedPos(), false);
                        } else {
                            level.destroyBlock(ctx.getClickedPos(), false);
                        }

                        int updatedMask = data.getDiscoveredTraits(plant.getId());
                        if (player instanceof ServerPlayer sp) {
                            NetworkManager.sendToPlayer(sp, new DiscoverPlantPacket(plant.getId(), updatedMask, newlyRevealed.ordinal()));
                            NetworkManager.sendToPlayer(sp, new SyncFullMasteryPacket(data.serializeNBT(level.registryAccess())));
                        }

                        // Particle burst around studied flower
                        if (level instanceof ServerLevel sl) {
                            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                    ctx.getClickedPos().getX() + 0.5,
                                    ctx.getClickedPos().getY() + 0.6,
                                    ctx.getClickedPos().getZ() + 0.5,
                                    15, 0.3, 0.3, 0.3, 0.05);
                            sl.sendParticles(ParticleTypes.ENCHANT,
                                    ctx.getClickedPos().getX() + 0.5,
                                    ctx.getClickedPos().getY() + 0.6,
                                    ctx.getClickedPos().getZ() + 0.5,
                                    12, 0.3, 0.3, 0.3, 0.1);
                        }

                        level.playSound(null, ctx.getClickedPos(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8f, 1.2f);
                        Component traitName = Component.translatable(newlyRevealed.getTranslationKey());
                        player.displayClientMessage(Component.translatable("message.mushokucraft.plant_trait_discovered", plant.getDisplayName(), traitName), true);
                    }
                }
            } else {
                // Open Herbarium directly on this plant if sneaking or already 100% studied
                PlayerMasteryData data = PlayerMasteryProvider.get(player);
                if (data != null && (player.isShiftKeyDown() || data.isPlantFullyDiscovered(plant.getId()))) {
                    openScreen(plant.getId());
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return super.useOn(ctx);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            openScreen(null);
        } else {
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1.0f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void openScreen(net.minecraft.resources.ResourceLocation targetPlantId) {
        EnvExecutor.runInEnv(Env.CLIENT, () -> () -> com.mushokucraft.client.gui.ClientScreenOpener.openHerbariumScreen(targetPlantId));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.mushokucraft.herbalist_book.desc").withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("tooltip.mushokucraft.herbalist_book.study_hint").withStyle(ChatFormatting.GOLD));
        tooltipComponents.add(Component.translatable("tooltip.mushokucraft.herbalist_book.read_hint").withStyle(ChatFormatting.YELLOW));

        if (Platform.getEnv() == EnvType.CLIENT) {
            EnvExecutor.runInEnv(Env.CLIENT, () -> () -> {
                int discovered = com.mushokucraft.client.gui.ClientScreenOpener.getClientDiscoveredPlantCount();
                if (discovered >= 0) {
                    int total = AlchemyPlants.getAll().size();
                    tooltipComponents.add(Component.translatable("tooltip.mushokucraft.herbalist_book.progress", discovered, total).withStyle(ChatFormatting.AQUA));
                }
            });
        }
    }
}
