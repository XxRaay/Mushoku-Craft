package com.mushokucraft.magic.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.MagicSchool;
import com.mushokucraft.magic.healing.HealingTargetHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Healing (Elementary Healing Magic / 初級治癒魔術).
 * Restores health to the aimed player or mob, or to the caster if sneaking / aiming at nothing.
 */
public class HealingOrbEntity extends AbstractMagicProjectileEntity {

    private static final EntityDataAccessor<Integer> DATA_TARGET_ID =
            SynchedEntityData.defineId(HealingOrbEntity.class, EntityDataSerializers.INT);

    private boolean activated = false;
    private int activeTicks = 0;

    public HealingOrbEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public HealingOrbEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.HEALING_ORB.get(), pLevel, pShooter);
        this.setNoGravity(true);
        this.setPos(pShooter.getX(), pShooter.getY(), pShooter.getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_TARGET_ID, -1);
    }

    public LivingEntity getTrackedTarget() {
        int id = this.entityData.get(DATA_TARGET_ID);
        if (id != -1 && this.level().getEntity(id) instanceof LivingEntity living) {
            return living;
        }
        return this.getOwner() instanceof LivingEntity living ? living : null;
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.HEALING;
    }

    @Override
    protected boolean customTickLogic() {
        return true;
    }

    private void triggerHeal(LivingEntity owner) {
        if (this.activated) return;
        this.activated = true;

        double range = MushokuConfig.HEALING_TARGET_RANGE.get();
        LivingEntity target = HealingTargetHelper.resolveSingleTarget(owner, this.level(), range);
        if (target == null || !target.isAlive()) {
            target = owner;
        }
        this.entityData.set(DATA_TARGET_ID, target.getId());
        this.setPos(target.getX(), target.getY(), target.getZ());

        float healAmount = HealingTargetHelper.calculateHealAmount(
                owner,
                MushokuConfig.HEALING_BASE_AMOUNT.get().floatValue(),
                this.getChargeScale()
        );
        float restored = HealingTargetHelper.applyDirectHeal(target, healAmount);
        HealingTargetHelper.notifyCaster(owner, target, healAmount, restored);

        if (this.level() instanceof ServerLevel sl) {
            HealingTargetHelper.spawnHealingBeam(sl, owner, target, ParticleTypes.HAPPY_VILLAGER);
            sl.sendParticles(ParticleTypes.HEART, target.getX(), target.getY() + target.getBbHeight() + 0.25, target.getZ(),
                    5, 0.35, 0.25, 0.35, 0.05);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                    18, 0.45, 0.55, 0.45, 0.06);
            sl.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.35f);
            sl.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7f, 1.4f);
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
            Vec3 look = owner.getLookAngle();
            Vec3 handPos = owner.getEyePosition().add(look.scale(1.1)).subtract(0.0, 0.3, 0.0);
            this.setPos(handPos.x, handPos.y, handPos.z);
            this.setDeltaMovement(Vec3.ZERO);
            if (this.level().isClientSide && this.tickCount % 3 == 0) {
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                        handPos.x + (this.random.nextDouble() - 0.5) * 0.5,
                        handPos.y + (this.random.nextDouble() - 0.5) * 0.5,
                        handPos.z + (this.random.nextDouble() - 0.5) * 0.5,
                        0.0, 0.03, 0.0);
            }
            return;
        }

        if (!this.level().isClientSide) {
            if (!this.activated) {
                triggerHeal(owner);
            }
            LivingEntity tracked = getTrackedTarget();
            if (tracked != null && tracked.isAlive()) {
                this.setPos(tracked.getX(), tracked.getY(), tracked.getZ());
            }
            this.activeTicks++;
            if (this.activeTicks >= 24) {
                this.discard();
            }
        } else {
            LivingEntity tracked = getTrackedTarget();
            if (tracked != null && tracked.isAlive()) {
                this.setPos(tracked.getX(), tracked.getY(), tracked.getZ());
                if (this.tickCount % 3 == 0) {
                    double a = this.tickCount * 0.45;
                    this.level().addParticle(ParticleTypes.END_ROD,
                            tracked.getX() + Math.cos(a) * 0.7,
                            tracked.getY() + 0.3 + (this.tickCount % 16) * 0.08,
                            tracked.getZ() + Math.sin(a) * 0.7,
                            0.0, 0.03, 0.0);
                }
            }
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (!this.level().isClientSide && this.getOwner() instanceof LivingEntity owner) {
            triggerHeal(owner);
        }
    }
}
