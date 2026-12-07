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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Ex Healing (Intermediate Healing Magic / 中級治癒魔術).
 * Delivers deep restorative magic to self, an aimed player, or an aimed mob:
 * restores heavy HP, extinguishes fire, cures bleeding, and applies Regeneration II.
 */
public class ExHealingEntity extends AbstractMagicProjectileEntity {

    private static final EntityDataAccessor<Integer> DATA_TARGET_ID =
            SynchedEntityData.defineId(ExHealingEntity.class, EntityDataSerializers.INT);

    private boolean activated = false;
    private int activeTicks = 0;

    public ExHealingEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public ExHealingEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.EX_HEALING.get(), pLevel, pShooter);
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

    private void triggerExHeal(LivingEntity owner) {
        if (this.activated) return;
        this.activated = true;

        double range = MushokuConfig.HEALING_TARGET_RANGE.get();
        LivingEntity target = HealingTargetHelper.resolveSingleTarget(owner, this.level(), range);
        if (target == null || !target.isAlive()) {
            target = owner;
        }
        this.entityData.set(DATA_TARGET_ID, target.getId());
        this.setPos(target.getX(), target.getY(), target.getZ());

        float charge = Math.max(1.0f, this.getChargeScale());
        float healAmount = HealingTargetHelper.calculateHealAmount(
                owner,
                MushokuConfig.EX_HEALING_BASE_AMOUNT.get().floatValue(),
                charge
        );
        float restored = HealingTargetHelper.applyDirectHeal(target, healAmount);
        HealingTargetHelper.cleanseDebuffs(target, false);

        int regenTicks = (int) (MushokuConfig.EX_HEALING_REGEN_TICKS.get() * (1.0f + (charge - 1.0f) * 0.35f));
        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenTicks, 1, false, true, true));

        if (target instanceof Player targetPlayer) {
            targetPlayer.getFoodData().eat(2, 0.2f);
        }

        HealingTargetHelper.notifyCaster(owner, target, healAmount, restored);

        if (this.level() instanceof ServerLevel sl) {
            HealingTargetHelper.spawnHealingBeam(sl, owner, target, ParticleTypes.END_ROD);
            sl.sendParticles(ParticleTypes.HEART, target.getX(), target.getY() + target.getBbHeight() + 0.35, target.getZ(),
                    8, 0.45, 0.35, 0.45, 0.05);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                    28, 0.55, 0.75, 0.55, 0.08);
            sl.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2f, 1.15f);
            sl.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.45f, 1.6f);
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
            Vec3 handPos = owner.getEyePosition().add(look.scale(1.15)).subtract(0.0, 0.3, 0.0);
            this.setPos(handPos.x, handPos.y, handPos.z);
            this.setDeltaMovement(Vec3.ZERO);
            if (this.level().isClientSide && this.tickCount % 2 == 0) {
                this.level().addParticle(ParticleTypes.END_ROD,
                        handPos.x + (this.random.nextDouble() - 0.5) * 0.65,
                        handPos.y + (this.random.nextDouble() - 0.5) * 0.65,
                        handPos.z + (this.random.nextDouble() - 0.5) * 0.65,
                        0.0, 0.04, 0.0);
            }
            return;
        }

        if (!this.level().isClientSide) {
            if (!this.activated) {
                triggerExHeal(owner);
            }
            LivingEntity tracked = getTrackedTarget();
            if (tracked != null && tracked.isAlive()) {
                this.setPos(tracked.getX(), tracked.getY(), tracked.getZ());
            }
            this.activeTicks++;
            if (this.activeTicks >= 34) {
                this.discard();
            }
        } else {
            LivingEntity tracked = getTrackedTarget();
            if (tracked != null && tracked.isAlive()) {
                this.setPos(tracked.getX(), tracked.getY(), tracked.getZ());
                if (this.tickCount % 2 == 0) {
                    double a = this.tickCount * 0.55;
                    double h = (this.tickCount % 20) / 20.0 * tracked.getBbHeight();
                    this.level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                            tracked.getX() + Math.cos(a) * 0.85,
                            tracked.getY() + h,
                            tracked.getZ() + Math.sin(a) * 0.85,
                            0.0, 0.05, 0.0);
                }
            }
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (!this.level().isClientSide && this.getOwner() instanceof LivingEntity owner) {
            triggerExHeal(owner);
        }
    }
}
