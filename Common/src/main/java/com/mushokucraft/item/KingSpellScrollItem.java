package com.mushokucraft.item;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.magic.LearningManager;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Locale;

/**
 * Rare King-Tier (Rank 5) Spell Scroll found in deep Labyrinth vaults and Boss chests.
 * Requires Saint-tier spell knowledge and high school mastery, and triggers the
 * Dual-QTE incantation ritual via LearningManager. Consumed only upon successful learning.
 */
public class KingSpellScrollItem extends Item {

    private final ResourceLocation spellId;
    private final MagicSchool school;
    private final ResourceLocation prerequisiteSpellId;

    public KingSpellScrollItem(Properties properties, ResourceLocation spellId, MagicSchool school, ResourceLocation prerequisiteSpellId) {
        super(properties);
        this.spellId = spellId;
        this.school = school;
        this.prerequisiteSpellId = prerequisiteSpellId;
    }

    public ResourceLocation getSpellId() {
        return spellId;
    }

    public MagicSchool getSchool() {
        return school;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            if (LearningManager.hasActiveLearning(sp.getUUID())) {
                return InteractionResultHolder.fail(stack);
            }
            PlayerMasteryData mastery = PlayerMasteryProvider.get(sp);
            if (mastery.getSpellMastery(spellId) > 0f) {
                sp.displayClientMessage(Component.translatable("message.mushokucraft.king_scroll.already_learned")
                        .withStyle(ChatFormatting.YELLOW), true);
                return InteractionResultHolder.fail(stack);
            }
            double minSchool = MushokuConfig.KING_SCROLL_MIN_SCHOOL_MASTERY.get();
            boolean hasSaint = mastery.getSpellMastery(prerequisiteSpellId) > 0f;
            boolean hasSchool = mastery.getSchoolMastery(school) >= (float) minSchool;
            if (!hasSaint || !hasSchool) {
                Component saintName = Component.translatable("spell.mushokucraft." + prerequisiteSpellId.getPath());
                int pct = (int) Math.round(minSchool * 100.0);
                sp.displayClientMessage(Component.translatable("message.mushokucraft.king_scroll.requirement", saintName, pct)
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(stack);
            }
            LearningManager.startLearning(sp, spellId);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.mushokucraft.king_scroll.rank")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.mushokucraft.king_scroll.spell",
                Component.translatable("spell.mushokucraft." + spellId.getPath()))
                .withStyle(ChatFormatting.AQUA));
        int pct = (int) Math.round(MushokuConfig.KING_SCROLL_MIN_SCHOOL_MASTERY.get() * 100.0);
        tooltip.add(Component.translatable("tooltip.mushokucraft.king_scroll.req",
                Component.translatable("spell.mushokucraft." + prerequisiteSpellId.getPath()),
                pct)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.mushokucraft.king_scroll.use")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
