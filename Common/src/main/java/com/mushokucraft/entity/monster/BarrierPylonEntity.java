package com.mushokucraft.entity.monster;

import com.mushokucraft.magic.entity.DisturbMagicEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Floating Kekkai Resonator Pylon summoned by Bastion Archon during its Impervious Dome phase.
 * Destroyed via melee, ranged attacks, spells, or instantly shattered by Disturb Magic.
 */
public class BarrierPylonEntity extends Mob {
    private static final EntityDataAccessor<Float> DATA_PHASE =
            SynchedEntityData.defineId(BarrierPylonEntity.class, EntityDataSerializers.FLOAT);

    @Nullable
    private UUID ownerUuid;
    private int maxLifetime = 900;
    private int missingOwnerTicks = 0;

    public BarrierPylonEntity(EntityType<? extends Mob> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE, 0.0F);
    }

    public void setOwnerUuid(@Nullable UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    @Nullable
    public UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public float getVisualPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    public void setVisualPhase(float phase) {
        this.entityData.set(DATA_PHASE, phase);
    }

    @Override
    protected void registerGoals() {
        // Stationary pylon crystal - no AI movement goals.
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
        // Immobile resonator
    }

    @Override
    public void knockback(double strength, double x, double z) {
        // Stationary
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean shouldDropExperience() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && source.getEntity() instanceof Monster) {
            return false;
        }
        boolean isDisturb = source.getDirectEntity() instanceof DisturbMagicEntity
                || source.getEntity() instanceof DisturbMagicEntity;
        float finalAmount = isDisturb ? Math.max(amount, this.getMaxHealth() + 10.0F) : amount;
        boolean damaged = super.hurt(source, finalAmount);
        if (damaged && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.0D, this.getZ(),
                    10, 0.35D, 0.45D, 0.35D, 0.08D);
        }
        return damaged;
    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(Vec3.ZERO);
        this.setYRot(this.getYRot() + 2.0F);
        this.yBodyRot = this.getYRot();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            if (this.tickCount > this.maxLifetime) {
                this.discard();
                return;
            }
            if (this.ownerUuid != null) {
                Entity owner = serverLevel.getEntity(this.ownerUuid);
                if (owner == null) {
                    if (++this.missingOwnerTicks >= 60) {
                        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.9D, this.getZ(),
                                10, 0.25D, 0.4D, 0.25D, 0.05D);
                        this.discard();
                    }
                    return;
                }
                this.missingOwnerTicks = 0;
                if (!(owner instanceof BastionArchonEntity archon) || !archon.isAlive() || !archon.isDomeActive()) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.9D, this.getZ(),
                            10, 0.25D, 0.4D, 0.25D, 0.05D);
                    this.discard();
                    return;
                }
                if (this.tickCount % 6 == 0) {
                    Vec3 start = this.position().add(0.0D, 1.0D, 0.0D);
                    Vec3 end = archon.position().add(0.0D, 1.9D, 0.0D);
                    int steps = 8;
                    for (int i = 1; i < steps; i++) {
                        double t = i / (double) steps;
                        Vec3 p = start.lerp(end, t);
                        serverLevel.sendParticles(ParticleTypes.ENCHANT, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
                    }
                }
            }
        }
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.2F, 0.85F);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.9F, 1.4F);
            serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.9D, this.getZ(),
                    24, 0.4D, 0.5D, 0.4D, 0.14D);
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.9D, this.getZ(),
                    18, 0.45D, 0.45D, 0.45D, 0.12D);

            if (this.ownerUuid != null && serverLevel.getEntity(this.ownerUuid) instanceof BastionArchonEntity archon) {
                archon.onPylonDestroyed(this.getUUID());
            }
        }
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= 5 && !this.level().isClientSide()) {
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.ownerUuid != null) {
            tag.putUUID("OwnerUUID", this.ownerUuid);
        }
        tag.putInt("MaxLifetime", this.maxLifetime);
        tag.putFloat("VisualPhase", this.getVisualPhase());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OwnerUUID")) {
            this.ownerUuid = tag.getUUID("OwnerUUID");
        }
        if (tag.contains("MaxLifetime")) {
            this.maxLifetime = tag.getInt("MaxLifetime");
        }
        if (tag.contains("VisualPhase")) {
            this.setVisualPhase(tag.getFloat("VisualPhase"));
        }
    }
}
