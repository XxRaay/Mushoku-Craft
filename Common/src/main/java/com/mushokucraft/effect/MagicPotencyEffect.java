package com.mushokucraft.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Beneficial status effect that amplifies magic damage and spellcasting focus.
 * Analogous to vanilla Strength for spells.
 */
public class MagicPotencyEffect extends MobEffect {

    public static final float DAMAGE_BONUS_PER_LEVEL = 0.15f; // +15% per level

    public MagicPotencyEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    public static float getDamageMultiplier(LivingEntity entity) {
        if (entity != null && entity.hasEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MAGIC_POTENCY))) {
            var inst = entity.getEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MAGIC_POTENCY));
            if (inst != null) {
                return 1.0f + (inst.getAmplifier() + 1) * DAMAGE_BONUS_PER_LEVEL;
            }
        }
        return 1.0f;
    }

    public static float getCastTimeReduction(LivingEntity entity) {
        if (entity != null && entity.hasEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MAGIC_POTENCY))) {
            var inst = entity.getEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MAGIC_POTENCY));
            if (inst != null) {
                return Math.min(0.50f, (inst.getAmplifier() + 1) * 0.10f); // Up to 50% cast reduction
            }
        }
        return 0.0f;
    }
}
