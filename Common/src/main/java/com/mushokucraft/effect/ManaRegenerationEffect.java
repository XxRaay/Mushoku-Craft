package com.mushokucraft.effect;

import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.event.ModGameEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Status effect that continually regenerates the player's mana.
 * Analogous to vanilla Regeneration.
 */
public class ManaRegenerationEffect extends MobEffect {

    public static final float REGEN_PER_LEVEL = 2.0f;

    public ManaRegenerationEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && entity instanceof ServerPlayer player) {
            PlayerMasteryData data = PlayerMasteryProvider.get(player);
            if (data != null) {
                float effectiveMax = data.getMaxMana() + com.mushokucraft.accessory.AccessoryHelper.getMaxManaBonus(player);
                if (data.getMana() < effectiveMax) {
                    float amount = 1.0f + (amplifier * 0.5f);
                    data.regenMana(amount, effectiveMax);
                    ModGameEvents.syncMana(player, data);
                }
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int i = 25 >> amplifier;
        return i > 0 ? duration % i == 0 : true;
    }

    public static float getRegenBonus(LivingEntity entity) {
        if (entity != null && entity.hasEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MANA_REGENERATION))) {
            var inst = entity.getEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MANA_REGENERATION));
            if (inst != null) {
                return (inst.getAmplifier() + 1) * REGEN_PER_LEVEL;
            }
        }
        return 0.0f;
    }
}
