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
 * High Healing (Advanced Healing Magic / 上級治癒魔術).
 * Unleashes a purifying emerald-gold lotus wave around the target or caster,
 * healing all allies, players, non-hostile mobs, and any directly aimed mob while
 * cleansing poison, wither, weakness, slowness, bleeding, and other harmful ailments.
 */
public class HighHealingEntity extends AbstractMagicProjectileEntity {

    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(HighHealingEntity.class, EntityDataSerializers.FLOAT);

    private boolean activated = false;
    private int activeTicks = 0;

    public HighHealingEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public HighHealingEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.HIGH_HEALING.get(), pLevel, pShooter);
        this.setNoGravity(true);
        HealingTargetHelper.AreaTarget area = HealingTargetHelper.resolveAreaTarget(
                pShooter, pLevel, MushokuConfig.HEALING_TARGET_RANGE.get()
        );
        this.setPos(area.centerPos().x, area.centerPos().y, area.centerPos().z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_RADIUS, 6.5f);
    }

    public float getEffectRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    public int getActiveTicks() {
        return this.activeTicks;
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.HEALING;
    }

    @Override
    protected boolean customTickLogic() {
        return true;
    }

    private void triggerWave(LivingEntity owner) {
        if (this.activated) return;
        this.activated = true;

        HealingTargetHelper.AreaTarget area = HealingTargetHelper.resolveAreaTarget(
                owner, this.level(), MushokuConfig.HEALING_TARGET_RANGE.get()
        );
        this.setPos(area.centerPos().x, area.centerPos().y, area.centerPos().z);

        float charge = Math.max(1.0f, this.getChargeScale());
        float radius = MushokuConfig.HIGH_HEALING_RADIUS.get().floatValue() * (1.0f + (charge - 1.0f) * 0.25f);
        this.entityData.set(DATA_RADIUS, radius);

        float healAmount = HealingTargetHelper.calculateHealAmount(
                owner,
                MushokuConfig.HIGH_HEALING_BASE_AMOUNT.get().floatValue(),
                charge
        );
        int regenTicks = (int) (MushokuConfig.HIGH_HEALING_REGEN_TICKS.get() * (1.0f + (charge - 1.0f) * 0.35f));

        AABB box = this.getBoundingBox().inflate(radius, radius * 0.85, radius);
        List<LivingEntity> candidates = this.level().getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
        int healedCount = 0;

        for (LivingEntity target : candidates) {
            if (target.position().distanceTo(this.position()) > radius + 0.6) {
                continue;
            }
            if (!HealingTargetHelper.shouldHealInArea(owner, target, area.explicitTarget())) {
                continue;
            }

            HealingTargetHelper.applyDirectHeal(target, healAmount);
            HealingTargetHelper.cleanseDebuffs(target, true);
            target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenTicks, 1, false, true, true));
            healedCount++;

            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.HEART, target.getX(), target.getY() + target.getBbHeight() + 0.3, target.getZ(),
                        4, 0.35, 0.25, 0.35, 0.04);
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                        14, 0.45, 0.55, 0.45, 0.06);
            }
        }

        if (owner instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.translatable("message.mushokucraft.healed_area",
                    healedCount, String.format(java.util.Locale.US, "%.1f", healAmount)), true);
        }

        if (this.level() instanceof ServerLevel sl) {
            if (area.explicitTarget() != null) {
                HealingTargetHelper.spawnHealingBeam(sl, owner, area.explicitTarget(), ParticleTypes.END_ROD);
            }
            sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.4, this.getZ(),
                    36, radius * 0.45, 0.6, radius * 0.45, 0.08);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.1f, 1.4f);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.3f, 1.1f);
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
            this.setPos(area.centerPos().x, area.centerPos().y, area.centerPos().z);
            this.setDeltaMovement(Vec3.ZERO);
            float previewR = MushokuConfig.HIGH_HEALING_RADIUS.get().floatValue()
                    * (1.0f + Math.max(0.0f, this.getChargeScale() - 1.0f) * 0.25f);
            if (!this.level().isClientSide) {
                this.entityData.set(DATA_RADIUS, previewR);
            }
            return;
        }

        if (!this.level().isClientSide) {
            if (!this.activated) {
                triggerWave(owner);
            }
            this.activeTicks++;
            if (this.activeTicks >= 36) {
                this.discard();
            }
        } else {
            this.activeTicks++;
            if (this.tickCount % 2 == 0) {
                float r = getEffectRadius();
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                double dist = this.random.nextDouble() * r;
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                        this.getX() + Math.cos(angle) * dist,
                        this.getY() + 0.2 + this.random.nextDouble() * 1.4,
                        this.getZ() + Math.sin(angle) * dist,
                        0.0, 0.05, 0.0);
            }
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (!this.level().isClientSide && this.getOwner() instanceof LivingEntity owner) {
            triggerWave(owner);
        }
    }
}
