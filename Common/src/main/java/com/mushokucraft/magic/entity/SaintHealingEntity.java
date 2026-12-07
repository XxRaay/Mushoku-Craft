package com.mushokucraft.magic.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.MagicSchool;
import com.mushokucraft.magic.healing.HealingTargetHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Saint Healing (Saint-Tier Healing Magic / 聖級治癒魔術).
 * Summons a radiant celestial pillar of restorative light at the target or caster.
 * Delivers massive initial healing, purifies all ailments, grants Absorption (golden hearts),
 * Regeneration III, and Resistance, and pulses sustained area healing for its duration.
 */
public class SaintHealingEntity extends AbstractMagicProjectileEntity {

    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(SaintHealingEntity.class, EntityDataSerializers.FLOAT);

    private boolean deployed = false;
    private int activeTicks = 0;
    private int maxDurationTicks = 160;
    private LivingEntity explicitTarget = null;

    public SaintHealingEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public SaintHealingEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.SAINT_HEALING.get(), pLevel, pShooter);
        this.setNoGravity(true);
        HealingTargetHelper.AreaTarget area = HealingTargetHelper.resolveAreaTarget(
                pShooter, pLevel, MushokuConfig.HEALING_TARGET_RANGE.get()
        );
        this.explicitTarget = area.explicitTarget();
        this.setPos(area.centerPos().x, area.centerPos().y, area.centerPos().z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_RADIUS, 9.0f);
    }

    public float getSanctumRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.HEALING;
    }

    @Override
    protected boolean customTickLogic() {
        return true;
    }

    private void deploySanctum(LivingEntity owner) {
        if (this.deployed) return;
        this.deployed = true;

        HealingTargetHelper.AreaTarget area = HealingTargetHelper.resolveAreaTarget(
                owner, this.level(), MushokuConfig.HEALING_TARGET_RANGE.get()
        );
        this.explicitTarget = area.explicitTarget();
        this.setPos(area.centerPos().x, area.centerPos().y, area.centerPos().z);

        float charge = Math.max(1.0f, this.getChargeScale());
        float radius = MushokuConfig.SAINT_HEALING_RADIUS.get().floatValue() * (1.0f + (charge - 1.0f) * 0.2f);
        this.entityData.set(DATA_RADIUS, radius);
        this.maxDurationTicks = (int) (MushokuConfig.SAINT_HEALING_DURATION_TICKS.get() * (1.0f + (charge - 1.0f) * 0.35f));

        float burstHeal = HealingTargetHelper.calculateHealAmount(
                owner,
                MushokuConfig.SAINT_HEALING_BASE_AMOUNT.get().floatValue(),
                charge
        );
        int absorptionTicks = (int) (MushokuConfig.SAINT_HEALING_ABSORPTION_TICKS.get() * (1.0f + (charge - 1.0f) * 0.3f));

        AABB box = this.getBoundingBox().inflate(radius, radius, radius);
        List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
        int healedCount = 0;

        for (LivingEntity target : targets) {
            if (target.position().distanceTo(this.position()) > radius + 0.75) {
                continue;
            }
            if (!HealingTargetHelper.shouldHealInArea(owner, target, this.explicitTarget)) {
                continue;
            }

            HealingTargetHelper.applyDirectHeal(target, burstHeal);
            HealingTargetHelper.cleanseDebuffs(target, true);
            target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, Math.max(120, this.maxDurationTicks), 2, false, true, true));
            target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, absorptionTicks, 1, false, true, true));
            target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Math.max(120, this.maxDurationTicks), 0, false, true, true));
            healedCount++;

            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.HEART, target.getX(), target.getY() + target.getBbHeight() + 0.4, target.getZ(),
                        7, 0.45, 0.3, 0.45, 0.05);
                sl.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                        16, 0.5, 0.8, 0.5, 0.06);
            }
        }

        if (owner instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.translatable("message.mushokucraft.saint_healed_area",
                    healedCount, String.format(java.util.Locale.US, "%.1f", burstHeal)), true);
        }

        if (this.level() instanceof ServerLevel sl) {
            if (this.explicitTarget != null) {
                HealingTargetHelper.spawnHealingBeam(sl, owner, this.explicitTarget, ParticleTypes.END_ROD);
            }
            sl.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.2, this.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
            sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(),
                    60, radius * 0.45, 2.5, radius * 0.45, 0.08);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.5f, 1.25f);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.45f, 1.35f);
        }
    }

    @Override
    public void tick() {
        super.tick();

        Entity ownerEntity = this.getOwner();
        if (!(ownerEntity instanceof LivingEntity owner) || !owner.isAlive()) {
            if (!this.level().isClientSide) {
                this.discard();
            }
            return;
        }

        if (this.isCharging()) {
            HealingTargetHelper.AreaTarget area = HealingTargetHelper.resolveAreaTarget(
                    owner, this.level(), MushokuConfig.HEALING_TARGET_RANGE.get()
            );
            this.explicitTarget = area.explicitTarget();
            this.setPos(area.centerPos().x, area.centerPos().y, area.centerPos().z);
            this.setDeltaMovement(Vec3.ZERO);
            float previewR = MushokuConfig.SAINT_HEALING_RADIUS.get().floatValue()
                    * (1.0f + Math.max(0.0f, this.getChargeScale() - 1.0f) * 0.2f);
            if (!this.level().isClientSide) {
                this.entityData.set(DATA_RADIUS, previewR);
            }
            return;
        }

        float r = getSanctumRadius();

        if (this.level().isClientSide) {
            if (this.tickCount % 2 == 0) {
                double a = this.random.nextDouble() * Math.PI * 2.0;
                double d = this.random.nextDouble() * r * 0.9;
                this.level().addParticle(ParticleTypes.END_ROD,
                        this.getX() + Math.cos(a) * d,
                        this.getY() + 0.2 + this.random.nextDouble() * 5.0,
                        this.getZ() + Math.sin(a) * d,
                        0.0, 0.06, 0.0);
                if (this.tickCount % 4 == 0) {
                    this.level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                            this.getX() + Math.cos(a) * d * 0.8,
                            this.getY() + 0.3 + this.random.nextDouble() * 2.2,
                            this.getZ() + Math.sin(a) * d * 0.8,
                            0.0, 0.04, 0.0);
                }
            }
            if (this.tickCount % 32 == 0) {
                this.level().playLocalSound(this.getX(), this.getY() + 1.0, this.getZ(),
                        SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.65f, 1.45f, false);
            }
            return;
        }

        if (!this.deployed) {
            deploySanctum(owner);
        }

        this.activeTicks++;
        if (this.activeTicks >= this.maxDurationTicks) {
            this.discard();
            return;
        }

        // Sustained restorative pulse every second inside the celestial pillar
        if (this.activeTicks % 20 == 0) {
            float tickHeal = HealingTargetHelper.calculateHealAmount(
                    owner,
                    MushokuConfig.SAINT_HEALING_TICK_HEAL.get().floatValue(),
                    this.getChargeScale()
            );
            AABB box = this.getBoundingBox().inflate(r, r, r);
            List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
            for (LivingEntity target : targets) {
                if (target.position().distanceTo(this.position()) > r + 0.75) {
                    continue;
                }
                if (!HealingTargetHelper.shouldHealInArea(owner, target, this.explicitTarget)) {
                    continue;
                }
                HealingTargetHelper.applyDirectHeal(target, tickHeal);
                HealingTargetHelper.cleanseDebuffs(target, true);
            }
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (!this.level().isClientSide && this.getOwner() instanceof LivingEntity owner) {
            deploySanctum(owner);
        }
    }
}
