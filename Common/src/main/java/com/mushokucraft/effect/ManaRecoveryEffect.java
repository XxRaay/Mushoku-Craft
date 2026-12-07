package com.mushokucraft.effect;

import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.event.ModGameEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Instantaneous status effect that directly replenishes mana.
 * Analogous to vanilla Instant Health.
 */
public class ManaRecoveryEffect extends MobEffect {

    public static final float BASE_RECOVERY = 30.0f;

    public ManaRecoveryEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean isInstantenous() {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        restoreMana(entity, amplifier);
        return true;
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity indirectSource, LivingEntity entity, int amplifier, double health) {
        restoreMana(entity, amplifier);
    }

    private void restoreMana(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && entity instanceof ServerPlayer player) {
            PlayerMasteryData data = PlayerMasteryProvider.get(player);
            if (data != null) {
                float effectiveMax = data.getMaxMana() + com.mushokucraft.accessory.AccessoryHelper.getMaxManaBonus(player);
                float amount = BASE_RECOVERY * (amplifier + 1);
                data.setMana(Math.min(effectiveMax, data.getMana() + amount));
                ModGameEvents.syncMana(player, data);
            }
        }
    }
}
