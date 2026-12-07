package com.mushokucraft.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

/**
 * Lingering dense campfire smoke cloud created by the North God smoke bomb.
 * Obscures visibility, blinds and slows enemies inside.
 */
public class NorthGodSmokeCloudEntity extends Entity {

    private int remainingTicks;
    private static final double RADIUS = 4.5;
    private UUID ownerUUID;
    private LivingEntity owner;

    public NorthGodSmokeCloudEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.remainingTicks = MushokuConfig.NORTH_GOD_SMOKE_DURATION.get();
    }

    public NorthGodSmokeCloudEntity(Level level, double x, double y, double z) {
        this(ModEntities.NORTH_GOD_SMOKE_CLOUD.get(), level);
        this.setPos(x, y, z);
    }

    public void setOwner(LivingEntity owner) {
        this.owner = owner;
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
        }
    }

    public void setOwnerUUID(UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    public LivingEntity getOwner() {
        if (this.owner != null && this.owner.isAlive()) {
            return this.owner;
        }
        if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            Entity ent = serverLevel.getEntity(this.ownerUUID);
            if (ent instanceof LivingEntity living) {
                this.owner = living;
                return living;
            }
        }
        return null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();

        remainingTicks--;
        if (remainingTicks <= 0) {
            this.discard();
            return;
        }

        Level level = this.level();
        if (level.isClientSide) {
            // Dense billowing smoke particles
            for (int i = 0; i < 8; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                double dist = this.random.nextDouble() * RADIUS;
                double px = this.getX() + Math.cos(angle) * dist;
                double py = this.getY() + this.random.nextDouble() * 2.5;
                double pz = this.getZ() + Math.sin(angle) * dist;

                double vx = (this.random.nextDouble() - 0.5) * 0.08;
                double vy = 0.04 + this.random.nextDouble() * 0.06;
                double vz = (this.random.nextDouble() - 0.5) * 0.08;

                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py, pz, vx, vy, vz);
                if (i % 2 == 0) {
                    level.addParticle(ParticleTypes.SMOKE, px, py, pz, vx * 0.5, vy, vz * 0.5);
                }
                if (i == 0) {
                    level.addParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, px, py, pz, vx, vy * 1.5, vz);
                }
            }

            if (remainingTicks % 20 == 0) {
                level.playLocalSound(this.getX(), this.getY(), this.getZ(),
                        SoundEvents.CAMPFIRE_CRACKLE, SoundSource.PLAYERS, 0.8f, 1.2f, false);
            }
        } else if (level instanceof ServerLevel serverLevel) {
            // Apply blindness & slowness to hostile/enemy entities inside smoke (excluding caster and allies!)
            LivingEntity caster = getOwner();
            UUID safeOwnerUUID = this.ownerUUID != null ? this.ownerUUID : (caster != null ? caster.getUUID() : null);

            AABB domain = this.getBoundingBox().inflate(RADIUS, 2.0, RADIUS);
            List<LivingEntity> enemies = serverLevel.getEntitiesOfClass(LivingEntity.class, domain,
                    e -> e.isAlive()
                            && !(e instanceof NorthGodCloneEntity)
                            && (caster == null || (e != caster && !e.isAlliedTo(caster)))
                            && (safeOwnerUUID == null || !e.getUUID().equals(safeOwnerUUID)));

            for (LivingEntity enemy : enemies) {
                enemy.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false, true));
                enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false, true));
            }

            // Sync some larger smoke particles from server to guarantee visibility
            if (remainingTicks % 4 == 0) {
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        this.getX(), this.getY() + 0.5, this.getZ(),
                        6, RADIUS * 0.5, 0.8, RADIUS * 0.5, 0.03);
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.remainingTicks = tag.getInt("RemainingTicks");
        if (tag.hasUUID("OwnerUUID")) {
            this.ownerUUID = tag.getUUID("OwnerUUID");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("RemainingTicks", this.remainingTicks);
        if (this.ownerUUID != null) {
            tag.putUUID("OwnerUUID", this.ownerUUID);
        }
    }
}
