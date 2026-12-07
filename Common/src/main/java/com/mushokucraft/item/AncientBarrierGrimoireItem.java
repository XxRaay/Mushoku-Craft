package com.mushokucraft.item;

import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Rare, weathered ancient grimoire used to study the Barrier Magic school.
 * Unlike standard elemental academy books, its faded runes are harder to decipher.
 */
public class AncientBarrierGrimoireItem extends MagicBookItem {

    public AncientBarrierGrimoireItem(Item.Properties properties, List<String> spellIds) {
        super(properties, "barrier", spellIds, "ancient_barrier_grimoire");
    }

    @Override
    public void openLearningScreen() {
        EnvExecutor.runInEnv(Env.CLIENT, () -> () -> com.mushokucraft.client.gui.ClientScreenOpener.openMagicBookScreen(this.elementPrefix, this.spellIds, true));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item.mushokucraft.ancient_barrier_grimoire.tooltip1").withStyle(ChatFormatting.GOLD));
        tooltipComponents.add(Component.translatable("item.mushokucraft.ancient_barrier_grimoire.tooltip2").withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("item.mushokucraft.ancient_barrier_grimoire.tooltip3").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
