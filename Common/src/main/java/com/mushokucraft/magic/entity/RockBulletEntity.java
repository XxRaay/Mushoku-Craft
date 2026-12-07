package com.mushokucraft.magic.entity;

import com.mushokucraft.init.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class RockBulletEntity extends AbstractMagicProjectileEntity {

    private static final EntityDataAccessor<Float> DATA_LAUNCH_X =
            SynchedEntityData.defineId(RockBulletEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LAUNCH_Y =
            SynchedEntityData.defineId(RockBulletEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LAUNCH_Z =
            SynchedEntityData.defineId(RockBulletEntity.class, EntityDataSerializers.FLOAT);

    public int spinTicks = 0;

    public RockBulletEntity(EntityType<? extends net.minecraft.world.entity.projectile.ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.maxFlightTicks = 100;
    }

    public RockBulletEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.ROCK_BULLET.get(), pLevel, pShooter);
        this.maxFlightTicks = 100;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_LAUNCH_X, 0.0F);
        pBuilder.define(DATA_LAUNCH_Y, 0.0F);
        pBuilder.define(DATA_LAUNCH_Z, 0.0F);
    }

    @Override
    public void shoot(double pX, double pY, double pZ, float pVelocity, float pInaccuracy) {
        super.shoot(pX, pY, pZ, pVelocity, pInaccuracy);
        Vec3 vel = this.getDeltaMovement();
        this.entityData.set(DATA_LAUNCH_X, (float) vel.x);
        this.entityData.set(DATA_LAUNCH_Y, (float) vel.y);
        this.entityData.set(DATA_LAUNCH_Z, (float) vel.z);
        this.hasImpulse = true;
    }

    public Vec3 getLaunchDirection() {
        return new Vec3(
                this.entityData.get(DATA_LAUNCH_X),
                this.entityData.get(DATA_LAUNCH_Y),
                this.entityData.get(DATA_LAUNCH_Z)
        );
    }

    @Override
    public void tick() {
        if (this.level().isClientSide && !this.isCharging()) {
            Vec3 launchVel = this.getLaunchDirection();
            if (launchVel.lengthSqr() > 1.0E-6) {
                // Restore unclamped velocity on client (ClientboundSetEntityMotionPacket clamps components at 3.9)
                double drag = Math.pow(0.99, this.flightTicks);
                Vec3 expectedVel = launchVel.scale(drag);
                if (this.getDeltaMovement().distanceToSqr(expectedVel) > 1.0E-4) {
                    this.setDeltaMovement(expectedVel);
                }
            }
        }
        super.tick();
    }

    @Override
    public float getSpin(float partialTicks) {
        return 0f;
    }

    @Override
    public boolean scalesWithCharge() {
        return false;
    }

    @Override
    public com.mushokucraft.magic.MagicSchool getMagicSchool() {
        return com.mushokucraft.magic.MagicSchool.EARTH;
    }

    @Override
    protected void onHitEntity(EntityHitResult pResult) {
        super.onHitEntity(pResult);
        if (!this.level().isClientSide) {
            float scale = this.getChargeScale();
            if (pResult.getEntity() instanceof LivingEntity target) {
                // Rock bullet has high physical damage
                net.minecraft.world.damagesource.DamageSource source = new net.minecraft.world.damagesource.DamageSource(
                    this.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(com.mushokucraft.init.ModDamageTypes.MAGIC),
                    this, this.getOwner()
                );
                float baseDmg = com.mushokucraft.config.MushokuConfig.ROCK_BULLET_BASE_DAMAGE.get().floatValue();
                float damage = com.mushokucraft.accessory.AccessoryHelper.applyMagicDamageBonus(this.getOwner(), this.getMagicSchool(), baseDmg * scale);
                target.hurt(source, damage);
            }
            this.discard();
        }
    }

    @Override
    protected void onHit(HitResult pResult) {
        super.onHit(pResult);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }
}





