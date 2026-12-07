package com.mushokucraft.effect;

import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.event.ModGameEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Harmful status effect that halts natural mana regeneration and drains current mana.
 * Analogous to a combination of Hunger and Poison applied to ether.
 */
public class ManaBurnoutEffect extends MobEffect {

    public static final float DRAIN_PER_LEVEL = 2.0f;

    public ManaBurnoutEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && entity instanceof ServerPlayer player) {
            PlayerMasteryData data = PlayerMasteryProvider.get(player);
            if (data != null && data.getMana() > 0.0f) {
                float drain = 1.0f + (amplifier * 0.75f);
                data.consumeMana(drain);
                ModGameEvents.syncMana(player, data);
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int i = 20 >> amplifier;
        return i > 0 ? duration % i == 0 : true;
    }

    public static boolean preventsRegen(LivingEntity entity) {
        return entity != null && entity.hasEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MANA_BURNOUT));
    }

    public static float getPenalty(LivingEntity entity) {
        if (entity != null && entity.hasEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MANA_BURNOUT))) {
            var inst = entity.getEffect(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.MANA_BURNOUT));
            if (inst != null) {
                return (inst.getAmplifier() + 1) * DRAIN_PER_LEVEL;
            }
        }
        return 0.0f;
    }
}
