package com.mushokucraft.entity.monster;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Telegraphed Spatial Rift ground hazard summoned by Warp Sentinel and Manatite Hydra.
 * Swirls during telegraphTicks before erupting with spatial damage and distortion.
 */
public class SpatialRiftEntity extends Entity {
    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(SpatialRiftEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_TELEGRAPH_TICKS =
            SynchedEntityData.defineId(SpatialRiftEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ACTIVE_TICKS =
            SynchedEntityData.defineId(SpatialRiftEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_AGE =
            SynchedEntityData.defineId(SpatialRiftEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUuid;
    private float burstDamage = 8.0F;

    public SpatialRiftEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public void configure(@Nullable LivingEntity owner, float radius, float burstDamage, int telegraphTicks, int activeTicks) {
        this.ownerUuid = owner != null ? owner.getUUID() : null;
        this.burstDamage = burstDamage;
        this.entityData.set(DATA_RADIUS, radius);
        this.entityData.set(DATA_TELEGRAPH_TICKS, telegraphTicks);
        this.entityData.set(DATA_ACTIVE_TICKS, activeTicks);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RADIUS, 2.2F);
        builder.define(DATA_TELEGRAPH_TICKS, 28);
        builder.define(DATA_ACTIVE_TICKS, 24);
        builder.define(DATA_AGE, 0);
    }

    public float getRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    public int getTelegraphTicks() {
        return this.entityData.get(DATA_TELEGRAPH_TICKS);
    }

    public int getActiveTicks() {
        return this.entityData.get(DATA_ACTIVE_TICKS);
    }

    public int getAge() {
        return this.entityData.get(DATA_AGE);
    }

    public boolean isErupting() {
        return getAge() >= getTelegraphTicks();
    }

    @Override
    public void tick() {
        super.tick();
        int age = getAge() + 1;
        this.entityData.set(DATA_AGE, age);

        int telegraph = getTelegraphTicks();
        int total = telegraph + getActiveTicks();
        float radius = getRadius();

        if (this.level().isClientSide()) {
            return;
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (age < telegraph) {
            if (age == 1) {
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_STARE, SoundSource.HOSTILE, 0.65F, 1.35F);
            }
            if (age % 3 == 0) {
                for (int i = 0; i < 6; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2.0D;
                    double r = radius * (0.4D + 0.6D * this.random.nextDouble());
                    serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                            this.getX() + Math.cos(a) * r,
                            this.getY() + 0.1D,
                            this.getZ() + Math.sin(a) * r,
                            1, 0.0D, 0.12D, 0.0D, 0.02D);
                }
            }
        } else if (age == telegraph) {
            erupt(serverLevel, radius, true);
        } else if (age <= total) {
            if ((age - telegraph) % 10 == 0) {
                erupt(serverLevel, radius, false);
            }
        } else {
            this.discard();
        }
    }

    private void erupt(ServerLevel serverLevel, float radius, boolean initialBurst) {
        LivingEntity owner = resolveOwner(serverLevel);
        if (initialBurst) {
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.75F);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.55F, 1.4F);
            serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, this.getX(), this.getY() + 0.5D, this.getZ(),
                    28, radius * 0.45D, 0.8D, radius * 0.45D, 0.08D);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.8D, this.getZ(),
                    24, radius * 0.4D, 1.1D, radius * 0.4D, 0.18D);
        } else {
            serverLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 0.3D, this.getZ(),
                    8, radius * 0.4D, 0.3D, radius * 0.4D, 0.05D);
        }

        AABB area = this.getBoundingBox().inflate(radius, 2.2D, radius);
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e ->
                isValidTarget(e, owner));
        double maxDistSqr = radius * radius;
        for (LivingEntity victim : victims) {
            double dx = victim.getX() - this.getX();
            double dz = victim.getZ() - this.getZ();
            if (dx * dx + dz * dz > maxDistSqr) {
                continue;
            }
            float dmg = initialBurst ? this.burstDamage : Math.max(2.0F, this.burstDamage * 0.3F);
            victim.hurt(this.damageSources().indirectMagic(this, owner), dmg);
            if (initialBurst) {
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 1));
                Vec3 dir = new Vec3(dx, 0.0D, dz);
                if (dir.lengthSqr() < 1.0E-4D) {
                    dir = new Vec3(this.random.nextDouble() - 0.5D, 0.0D, this.random.nextDouble() - 0.5D);
                }
                dir = dir.normalize();
                victim.push(dir.x * 0.38D, 0.28D, dir.z * 0.38D);
                victim.hurtMarked = true;
            }
        }
    }

    private static boolean isValidTarget(LivingEntity e, @Nullable LivingEntity owner) {
        if (!e.isAlive() || e == owner || e instanceof Monster
                || e instanceof BarrierPylonEntity || e instanceof ArmorStand) {
            return false;
        }
        if (e.isSpectator() || (e instanceof Player p && p.isCreative())) {
            return false;
        }
        return owner == null || !owner.isAlliedTo(e);
    }

    @Nullable
    private LivingEntity resolveOwner(ServerLevel serverLevel) {
        if (this.ownerUuid == null) {
            return null;
        }
        Entity e = serverLevel.getEntity(this.ownerUuid);
        return e instanceof LivingEntity le ? le : null;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Age")) this.entityData.set(DATA_AGE, tag.getInt("Age"));
        if (tag.contains("TelegraphTicks")) this.entityData.set(DATA_TELEGRAPH_TICKS, tag.getInt("TelegraphTicks"));
        if (tag.contains("ActiveTicks")) this.entityData.set(DATA_ACTIVE_TICKS, tag.getInt("ActiveTicks"));
        if (tag.contains("Radius")) this.entityData.set(DATA_RADIUS, tag.getFloat("Radius"));
        if (tag.contains("BurstDamage")) this.burstDamage = tag.getFloat("BurstDamage");
        if (tag.hasUUID("OwnerUUID")) this.ownerUuid = tag.getUUID("OwnerUUID");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", getAge());
        tag.putInt("TelegraphTicks", getTelegraphTicks());
        tag.putInt("ActiveTicks", getActiveTicks());
        tag.putFloat("Radius", getRadius());
        tag.putFloat("BurstDamage", this.burstDamage);
        if (this.ownerUuid != null) {
            tag.putUUID("OwnerUUID", this.ownerUuid);
        }
    }
}
