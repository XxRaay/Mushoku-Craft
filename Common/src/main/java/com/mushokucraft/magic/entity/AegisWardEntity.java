package com.mushokucraft.magic.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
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
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Aegis Ward (Elementary Barrier Magic).
 * Wraps the caster in a personal golden hexagonal barrier that absorbs incoming damage,
 * extinguishes fire, and knocks back close attackers on deployment.
 */
public class AegisWardEntity extends AbstractMagicProjectileEntity {

    private static final Map<UUID, AegisWardEntity> ACTIVE_WARDS = new ConcurrentHashMap<>();

    private static final EntityDataAccessor<Float> DATA_WARD_RATIO =
            SynchedEntityData.defineId(AegisWardEntity.class, EntityDataSerializers.FLOAT);

    private float wardHp = 10.0f;
    private float maxWardHp = 10.0f;
    private int activeTicks = 0;
    private int maxDurationTicks = 200;
    private boolean activated = false;

    public AegisWardEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public AegisWardEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.AEGIS_WARD.get(), pLevel, pShooter);
        this.setNoGravity(true);
        this.setPos(pShooter.getX(), pShooter.getY(), pShooter.getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_WARD_RATIO, 1.0f);
    }

    public float getWardRatio() {
        return this.entityData.get(DATA_WARD_RATIO);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.BARRIER;
    }

    @Override
    protected boolean customTickLogic() {
        return true;
    }

    private void activateWard(LivingEntity owner) {
        if (this.activated) return;
        this.activated = true;

        float schoolMastery = 0.0f;
        if (owner instanceof ServerPlayer sp) {
            PlayerMasteryData data = PlayerMasteryProvider.get(sp);
            if (data != null) {
                schoolMastery = data.getSchoolMastery(MagicSchool.BARRIER);
            }
        }

        float charge = Math.max(1.0f, this.getChargeScale());
        float chargeMult = 1.0f + (charge - 1.0f) * 0.65f;
        this.maxWardHp = MushokuConfig.AEGIS_WARD_MAX_ABSORB.get().floatValue()
                * (1.0f + schoolMastery * 0.6f) * chargeMult;
        this.wardHp = this.maxWardHp;
        this.maxDurationTicks = (int) (MushokuConfig.AEGIS_WARD_DURATION_TICKS.get() * (1.0f + (charge - 1.0f) * 0.35f));
        this.entityData.set(DATA_WARD_RATIO, 1.0f);

        AegisWardEntity previous = ACTIVE_WARDS.put(owner.getUUID(), this);
        if (previous != null && previous != this && previous.isAlive()) {
            previous.discard();
        }

        owner.clearFire();
        owner.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Math.min(80, maxDurationTicks), 0, false, false, true));

        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2f, 1.2f);
            sl.playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                    SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.9f, 1.4f);

            // Initial kinetic ward pulse pushes back melee threats
            AABB box = owner.getBoundingBox().inflate(2.8);
            List<LivingEntity> nearby = sl.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != owner && e.isAlive() && !e.isAlliedTo(owner));
            for (LivingEntity target : nearby) {
                Vec3 push = target.position().subtract(owner.position());
                Vec3 horiz = new Vec3(push.x, 0.0, push.z);
                if (horiz.lengthSqr() > 1.0E-4) {
                    horiz = horiz.normalize();
                } else {
                    horiz = new Vec3(0.0, 0.0, 1.0);
                }
                target.push(horiz.x * 0.9, 0.3, horiz.z * 0.9);
                target.hasImpulse = true;
            }
            sl.sendParticles(ParticleTypes.WAX_ON, owner.getX(), owner.getY() + 1.0, owner.getZ(),
                    20, 0.8, 0.8, 0.8, 0.15);
        }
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

        this.setPos(owner.getX(), owner.getY(), owner.getZ());
        this.setDeltaMovement(Vec3.ZERO);

        if (this.isCharging()) {
            if (this.level().isClientSide && this.tickCount % 3 == 0) {
                this.level().addParticle(ParticleTypes.ENCHANT,
                        owner.getX() + (this.random.nextDouble() - 0.5) * 1.4,
                        owner.getY() + 0.5 + this.random.nextDouble() * 1.2,
                        owner.getZ() + (this.random.nextDouble() - 0.5) * 1.4,
                        0, 0.04, 0);
            }
            return;
        }

        if (!this.level().isClientSide) {
            if (!this.activated) {
                activateWard(owner);
            }
            this.activeTicks++;
            if (this.activeTicks >= this.maxDurationTicks || this.wardHp <= 0.0f) {
                this.discard();
            }
        } else if (this.tickCount % 5 == 0) {
            double angle = (this.tickCount * 0.25) % (Math.PI * 2.0);
            this.level().addParticle(ParticleTypes.WAX_ON,
                    owner.getX() + Math.cos(angle) * 0.95,
                    owner.getY() + 0.9 + Math.sin(this.tickCount * 0.15) * 0.3,
                    owner.getZ() + Math.sin(angle) * 0.95,
                    0, 0.01, 0);
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (!this.level().isClientSide && this.getOwner() instanceof LivingEntity owner) {
            activateWard(owner);
        }
    }

    /**
     * Called from ModGameEvents LIVING_HURT to absorb damage against an active Aegis Ward.
     *
     * @return true if the ward absorbed the hit and the damage event should be cancelled.
     */
    public static boolean absorbIncomingDamage(ServerPlayer player, DamageSource source, float amount) {
        if (amount <= 0.0f || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        AegisWardEntity ward = ACTIVE_WARDS.get(player.getUUID());
        if (ward == null || !ward.isAlive() || !ward.activated || ward.wardHp <= 0.0f) {
            return false;
        }

        ward.wardHp -= amount;
        ward.entityData.set(DATA_WARD_RATIO, Math.max(0.0f, ward.wardHp / Math.max(1.0f, ward.maxWardHp)));

        ServerLevel sl = (ServerLevel) player.level();
        sl.sendParticles(ParticleTypes.ENCHANTED_HIT, player.getX(), player.getY() + 1.0, player.getZ(),
                10, 0.45, 0.5, 0.45, 0.1);

        if (source.getEntity() instanceof LivingEntity attacker && attacker != player) {
            Vec3 push = attacker.position().subtract(player.position());
            Vec3 horiz = new Vec3(push.x, 0.0, push.z);
            if (horiz.lengthSqr() > 1.0E-4) {
                horiz = horiz.normalize();
                attacker.push(horiz.x * 0.55, 0.18, horiz.z * 0.55);
                attacker.hasImpulse = true;
            }
        }

        if (ward.wardHp <= 0.0f) {
            sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.1f, 1.35f);
            sl.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0, player.getZ(),
                    18, 0.6, 0.6, 0.6, 0.2);
            ward.discard();
        } else {
            sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 1.3f);
        }
        return true;
    }

    public static boolean shatterWard(LivingEntity target) {
        AegisWardEntity ward = ACTIVE_WARDS.remove(target.getUUID());
        if (ward != null && ward.isAlive()) {
            ward.discard();
            return true;
        }
        return false;
    }

    @Override
    public void remove(RemovalReason reason) {
        Entity owner = this.getOwner();
        if (owner != null) {
            ACTIVE_WARDS.remove(owner.getUUID(), this);
        }
        super.remove(reason);
    }
}
