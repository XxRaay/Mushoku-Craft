package com.mushokucraft.item;

import com.mushokucraft.combat.SwordStyle;
import com.mushokucraft.data.PlayerMasteryData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public class WaterGodScrollItem extends AbstractScrollItem {

    private static final int USE_DURATION = 50;
    private static final float MANA_PER_TICK = 20.0f;

    public WaterGodScrollItem(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean hasAlreadyLearned(PlayerMasteryData data) {
        return data.hasUnlockedWaterGodDomain();
    }

    @Override
    protected Component getAlreadyLearnedMessage() {
        return Component.translatable("message.mushokucraft.already_unlocked_water_god_domain");
    }

    @Override
    protected boolean meetsMasteryRequirement(PlayerMasteryData data) {
        return data.getStanceMastery(SwordStyle.WATER_GOD) >= 1.0f;
    }

    @Override
    protected Component getMasteryRequirementMessage() {
        return Component.translatable("message.mushokucraft.requires_water_god_mastery");
    }

    @Override
    protected void learnSpell(Player player, PlayerMasteryData data) {
        data.setUnlockedWaterGodDomain(true);
    }

    @Override
    protected Component getLearnedMessage() {
        return Component.translatable("message.mushokucraft.unlocked_water_god_domain");
    }

    @Override
    protected int getScrollUseDuration() {
        return USE_DURATION;
    }

    @Override
    protected float getManaPerTick() {
        return MANA_PER_TICK;
    }
}
