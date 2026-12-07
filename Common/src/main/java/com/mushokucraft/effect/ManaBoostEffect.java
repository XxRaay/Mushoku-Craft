package com.mushokucraft.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Status effect that expands the player's maximum mana pool while active.
 * Analogous to vanilla Health Boost.
 */
public class ManaBoostEffect extends MobEffect {

    public static final float BONUS_PER_LEVEL = 50.0f;

    public ManaBoostEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    public static float getBonus(LivingEntity entity) {
        if (entity != null && entity.hasEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MANA_BOOST))) {
            var inst = entity.getEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MANA_BOOST));
            if (inst != null) {
                return (inst.getAmplifier() + 1) * BONUS_PER_LEVEL;
            }
        }
        return 0.0f;
    }
}
