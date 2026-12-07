package com.mushokucraft.magic.entity;

import com.mushokucraft.accessory.AccessoryHelper;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModDamageTypes;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Absolute Bastion (Saint Barrier Magic / 聖級結界魔術).
 * Projects a colossal multi-ring golden fortress dome around the caster that disintegrates
 * all incoming projectiles, repels and reflects damage upon encroaching foes, and blesses
 * allies inside with supreme resilience and regeneration.
 */
public class AbsoluteBastionEntity extends AbstractMagicProjectileEntity {

    private static final EntityDataAccessor<Float> DATA_BASTION_RADIUS =
            SynchedEntityData.defineId(AbsoluteBastionEntity.class, EntityDataSerializers.FLOAT);

    private int activeTicks = 0;
    private int reflectCooldown = 0;
    private boolean wasEverCharging = false;

    public AbsoluteBastionEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public AbsoluteBastionEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.ABSOLUTE_BASTION.get(), pLevel, pShooter);
        this.setNoGravity(true);
        this.setPos(pShooter.getX(), pShooter.getY(), pShooter.getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_BASTION_RADIUS, 10.0f);
    }

    public float getBastionRadius() {
        return this.entityData.get(DATA_BASTION_RADIUS);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.BARRIER;
    }

    @Override
    protected boolean customTickLogic() {
        return true;
    }

    public void shatterFromDisturb(ServerLevel sl) {
        sl.playSound(null, this.getX(), this.getY() + 1.0, this.getZ(),
                SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.5f, 0.7f);
        sl.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 2.0, this.getZ(),
                45, 3.0, 2.0, 3.0, 0.2);
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();

        LivingEntity owner = (LivingEntity) this.getOwner();
        if (owner == null || !owner.isAlive()) {
            if (!this.level().isClientSide) {
                this.discard();
            }
            return;
        }

        // Anchor to caster
        this.setPos(owner.getX(), owner.getY(), owner.getZ());
        this.setDeltaMovement(Vec3.ZERO);

        float radius = MushokuConfig.ABSOLUTE_BASTION_RADIUS.get().floatValue()
                * (1.0f + Math.max(0.0f, this.getChargeScale() - 1.0f) * 0.2f);
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_BASTION_RADIUS, radius);
        } else {
            radius = getBastionRadius();
        }

        if (this.level().isClientSide) {
            if (this.tickCount % 2 == 0) {
                double a = this.random.nextDouble() * Math.PI * 2.0;
                this.level().addParticle(ParticleTypes.END_ROD,
                        this.getX() + Math.cos(a) * radius,
                        this.getY() + 0.5 + this.random.nextDouble() * (radius * 0.55),
                        this.getZ() + Math.sin(a) * radius,
                        0, 0.04, 0);
            }
            if (this.tickCount % 32 == 0) {
                this.level().playLocalSound(this.getX(), this.getY() + 1.0, this.getZ(),
                        SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.8f, 1.35f, false);
            }
            return;
        }

        ServerLevel sl = (ServerLevel) this.level();
        if (this.reflectCooldown > 0) {
            this.reflectCooldown--;
        }

        AABB box = this.getBoundingBox().inflate(radius + 2.0, radius + 2.0, radius + 2.0);

        // 1. Disintegrate ALL hostile projectiles entering the Bastion
        List<Projectile> projectiles = sl.getEntitiesOfClass(Projectile.class, box,
                p -> p != this && p.isAlive() && p.getOwner() != owner);
        for (Projectile proj : projectiles) {
            if (proj.position().distanceTo(this.position()) <= radius + 0.8) {
                sl.sendParticles(ParticleTypes.FLASH, proj.getX(), proj.getY(), proj.getZ(), 1, 0, 0, 0, 0);
                sl.sendParticles(ParticleTypes.WAX_ON, proj.getX(), proj.getY(), proj.getZ(), 12, 0.2, 0.2, 0.2, 0.1);
                sl.playSound(null, proj.getX(), proj.getY(), proj.getZ(),
                        SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 1.4f);
                proj.discard();
            }
        }

        // 2. Repel enemies + reflect barrier shock; bless caster & allies inside
        float reflectDmg = AccessoryHelper.applyMagicDamageBonus(owner, MagicSchool.BARRIER,
                MushokuConfig.ABSOLUTE_BASTION_REFLECT_DAMAGE.get().floatValue());
        DamageSource reflectSrc = new DamageSource(
                sl.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.MAGIC),
                this, owner
        );

        List<LivingEntity> entities = sl.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
        for (LivingEntity living : entities) {
            double dx = living.getX() - this.getX();
            double dz = living.getZ() - this.getZ();
            double horizDist = Math.sqrt(dx * dx + dz * dz);
            double fullDist = living.position().distanceTo(this.position());

            boolean isFriendly = living == owner
                    || living.isAlliedTo(owner)
                    || (living instanceof Player && owner instanceof Player && !sl.getServer().isPvpAllowed());

            if (isFriendly) {
                if (fullDist <= radius && this.tickCount % 15 == 0) {
                    living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 1, false, false, true));
                    living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 1, false, false, true));
                    living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false, true));
                    living.clearFire();
                }
            } else {
                if (horizDist <= radius + 0.6 && living.getY() <= this.getY() + radius + 1.0) {
                    Vec3 out = horizDist > 1.0E-4 ? new Vec3(dx / horizDist, 0.0, dz / horizDist) : new Vec3(1, 0, 0);
                    living.setDeltaMovement(out.x * 1.15, 0.28, out.z * 1.15);
                    living.hasImpulse = true;
                    if (this.reflectCooldown <= 0) {
                        living.hurt(reflectSrc, reflectDmg);
                        sl.sendParticles(ParticleTypes.END_ROD, living.getX(), living.getY() + 1.0, living.getZ(),
                                12, 0.3, 0.4, 0.3, 0.08);
                        sl.playSound(null, living.getX(), living.getY(), living.getZ(),
                                SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.45f, 1.8f);
                    }
                }
            }
        }
        if (this.reflectCooldown <= 0) {
            this.reflectCooldown = 12;
        }

        // 3. Channeling and linger lifecycle (matches Saint-rank Typhoon / Flashover)
        if (this.isCharging()) {
            this.wasEverCharging = true;
            this.activeTicks = 0;
        } else {
            this.activeTicks++;
            int maxLinger = this.wasEverCharging ? 120 : 240;
            if (this.activeTicks > maxLinger) {
                this.discard();
            }
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        // Channeled Saint Bastion anchored to caster; do not launch
    }
}
