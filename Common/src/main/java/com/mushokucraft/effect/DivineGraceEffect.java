package com.mushokucraft.effect;

import com.mushokucraft.init.ModEffects;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.List;

/**
 * Beneficial status effect granted by King-Tier Healing spell "Divine Revival".
 * Acts as a Totem of Undying: upon taking lethal damage, prevents death, restores
 * health, purifies harmful effects, and plays the totem resurrection effect.
 */
public class DivineGraceEffect extends MobEffect {

    public DivineGraceEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    public static void register() {
        EntityEvent.LIVING_DEATH.register((entity, source) -> {
            if (entity.level().isClientSide() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                return EventResult.pass();
            }
            Holder<MobEffect> graceHolder = ModEffects.holder(ModEffects.DIVINE_GRACE);
            if (!entity.hasEffect(graceHolder)) {
                return EventResult.pass();
            }

            entity.removeEffect(graceHolder);
            entity.setHealth(Math.max(4.0f, entity.getMaxHealth() * 0.5f));

            Holder<MobEffect> deathCheatingHolder = ModEffects.holder(ModEffects.DEATH_CHEATING);
            List<Holder<MobEffect>> harmful = new ArrayList<>();
            for (MobEffectInstance inst : entity.getActiveEffects()) {
                if (inst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL
                        && !inst.getEffect().equals(deathCheatingHolder)) {
                    harmful.add(inst.getEffect());
                }
            }
            for (Holder<MobEffect> eff : harmful) {
                entity.removeEffect(eff);
            }

            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
            DeathCheatingEffect.applyOrStack(entity);

            if (entity.level() instanceof ServerLevel serverLevel) {
                serverLevel.broadcastEntityEvent(entity, (byte) 35);
                serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                        entity.getX(), entity.getY() + 1.0, entity.getZ(), 45, 0.5, 0.8, 0.5, 0.25);
                serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 1.0f);
            }

            return EventResult.interruptFalse();
        });
    }
}
