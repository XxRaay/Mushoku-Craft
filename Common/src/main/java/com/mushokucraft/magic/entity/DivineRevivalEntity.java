package com.mushokucraft.magic.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.MagicSchool;
import com.mushokucraft.magic.healing.HealingTargetHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * Divine Revival (King-Tier Healing Magic).
 * Purges all harmful curses/ailments, restores massive health to the caster and allies,
 * and grants prolonged Regeneration III, Absorption III, Resistance II, and Fire Resistance.
 */
public class DivineRevivalEntity extends AbstractMagicProjectileEntity {

    private int ageTicks = 0;
    private boolean burstApplied = false;

    public DivineRevivalEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public DivineRevivalEntity(Level level, LivingEntity shooter) {
        super(ModEntities.DIVINE_REVIVAL.get(), level, shooter);
        this.setNoGravity(true);
        HealingTargetHelper.AreaTarget area = HealingTargetHelper.resolveAreaTarget(
                shooter, level, MushokuConfig.HEALING_TARGET_RANGE.get()
        );
        this.setPos(area.centerPos().x, area.centerPos().y, area.centerPos().z);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.HEALING;
    }

    @Override
    protected boolean customTickLogic() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) this.level();
        ageTicks++;

        float charge = Math.max(1.0f, this.getChargeScale());
        double radius = MushokuConfig.DIVINE_REVIVAL_RADIUS.get() * (1.0 + (charge - 1.0) * 0.2);

        if (!burstApplied) {
            burstApplied = true;
            applyRevivalBurst(serverLevel, radius, charge);
        }

        // Ascending sacred light pillar
        for (int i = 0; i < 8; i++) {
            double a = ageTicks * 0.25 + (Math.PI * 2.0 * i / 8.0);
            double r = radius * 0.45;
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    this.getX() + Math.cos(a) * r,
                    this.getY() + (ageTicks % 20) * 0.35,
                    this.getZ() + Math.sin(a) * r,
                    1, 0.05, 0.1, 0.05, 0.01);
        }

        if (ageTicks % 20 == 0) {
            Entity owner = this.getOwner();
            AABB box = new AABB(this.getX() - radius, this.getY() - 3.0, this.getZ() - radius,
                    this.getX() + radius, this.getY() + 6.0, this.getZ() + radius);
            for (LivingEntity ally : serverLevel.getEntitiesOfClass(LivingEntity.class, box,
                    e -> isFriendly(e, owner))) {
                ally.heal(3.0f * charge);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, ally.getX(), ally.getY() + 1.0, ally.getZ(),
                        5, 0.4, 0.5, 0.4, 0.02);
            }
        }

        if (ageTicks >= 80) {
            this.discard();
        }
    }

    private void applyRevivalBurst(ServerLevel level, double radius, float charge) {
        Entity owner = this.getOwner();
        LivingEntity livingOwner = owner instanceof LivingEntity le ? le : null;
        float heal = HealingTargetHelper.calculateHealAmount(
                livingOwner,
                MushokuConfig.DIVINE_REVIVAL_HEAL_AMOUNT.get().floatValue(),
                charge
        );
        int buffTicks = (int) (MushokuConfig.DIVINE_REVIVAL_BUFF_TICKS.get() * (1.0 + (charge - 1.0) * 0.25));

        level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0, this.getZ(), 2, 0.3, 0.3, 0.3, 0.0);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 1.0, this.getZ(), 90, 2.0, 2.0, 2.0, 0.25);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2.0f, 1.35f);

        AABB box = new AABB(this.getX() - radius, this.getY() - 4.0, this.getZ() - radius,
                this.getX() + radius, this.getY() + 6.0, this.getZ() + radius);
        for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, box, e -> isFriendly(e, owner))) {
            ally.heal(heal);
            // Cleanse all harmful effects except Death Cheating
            Holder<MobEffect> deathCheatingHolder = com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.DEATH_CHEATING);
            List<Holder<MobEffect>> toRemove = new ArrayList<>();
            for (MobEffectInstance inst : ally.getActiveEffects()) {
                if (inst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL
                        && !inst.getEffect().equals(deathCheatingHolder)) {
                    toRemove.add(inst.getEffect());
                }
            }
            for (Holder<MobEffect> eff : toRemove) {
                ally.removeEffect(eff);
            }
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, buffTicks, 2));
            ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, buffTicks, 2));
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, buffTicks, 1));
            ally.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, buffTicks, 0));
            int baseTotemTicks = (int) (MushokuConfig.DIVINE_REVIVAL_TOTEM_TICKS.get() * (1.0 + (charge - 1.0) * 0.25));
            int divisor = com.mushokucraft.effect.DeathCheatingEffect.getDurationDivisor(ally);
            int totemTicks = Math.max(40, baseTotemTicks / divisor);
            ally.addEffect(new MobEffectInstance(com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.DIVINE_GRACE), totemTicks, 0));
        }
    }

    private boolean isFriendly(LivingEntity target, Entity owner) {
        if (!target.isAlive()) return false;
        if (target == owner) return true;
        if (owner != null && target.isAlliedTo(owner)) return true;
        return target instanceof Player;
    }
}
