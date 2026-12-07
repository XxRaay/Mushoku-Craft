package com.mushokucraft.effect;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * Stacking anti-abuse debuff applied after Divine Grace saves an entity from death.
 * Each stack doubles the duration divisor (2x, 4x, 8x, ...) for future Divine Grace applications
 * and extends the debuff's own duration while increasing its level.
 */
public class DeathCheatingEffect extends MobEffect {

    public DeathCheatingEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    public static int getDurationDivisor(LivingEntity entity) {
        if (entity == null) {
            return 1;
        }
        Holder<MobEffect> holder = ModEffects.holder(ModEffects.DEATH_CHEATING);
        MobEffectInstance inst = entity.getEffect(holder);
        if (inst == null) {
            return 1;
        }
        int shift = Math.min(10, inst.getAmplifier() + 1);
        return 1 << shift;
    }

    public static void applyOrStack(LivingEntity entity) {
        if (entity == null) {
            return;
        }
        Holder<MobEffect> holder = ModEffects.holder(ModEffects.DEATH_CHEATING);
        MobEffectInstance existing = entity.getEffect(holder);
        int baseTicks = MushokuConfig.DIVINE_REVIVAL_DEATH_CHEATING_TICKS.get();
        if (existing == null) {
            entity.addEffect(new MobEffectInstance(holder, baseTicks, 0));
        } else {
            int newAmplifier = Math.min(9, existing.getAmplifier() + 1);
            int newDuration = existing.getDuration() + baseTicks;
            entity.addEffect(new MobEffectInstance(holder, newDuration, newAmplifier));
        }
    }
}
