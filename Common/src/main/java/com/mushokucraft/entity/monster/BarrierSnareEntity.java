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
 * Telegraphed Kekkai Snare trap cast by Seal Weaver and Bastion Archon.
 * Charges briefly, then locks/slows caught players inside a shimmering golden barrier ring
 * unless broken early by Disturb Magic or dashing clear.
 */
public class BarrierSnareEntity extends Entity {
    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(BarrierSnareEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_TELEGRAPH_TICKS =
            SynchedEntityData.defineId(BarrierSnareEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_DURATION_TICKS =
            SynchedEntityData.defineId(BarrierSnareEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_AGE =
            SynchedEntityData.defineId(BarrierSnareEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUuid;
    private float impactDamage = 5.5F;

    public BarrierSnareEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public void configure(@Nullable LivingEntity owner, float radius, float impactDamage, int telegraphTicks, int durationTicks) {
        this.ownerUuid = owner != null ? owner.getUUID() : null;
        this.impactDamage = impactDamage;
        this.entityData.set(DATA_RADIUS, radius);
        this.entityData.set(DATA_TELEGRAPH_TICKS, telegraphTicks);
        this.entityData.set(DATA_DURATION_TICKS, durationTicks);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RADIUS, 1.7F);
        builder.define(DATA_TELEGRAPH_TICKS, 22);
        builder.define(DATA_DURATION_TICKS, 60);
        builder.define(DATA_AGE, 0);
    }

    public float getRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    public int getTelegraphTicks() {
        return this.entityData.get(DATA_TELEGRAPH_TICKS);
    }

    public int getDurationTicks() {
        return this.entityData.get(DATA_DURATION_TICKS);
    }

    public int getAge() {
        return this.entityData.get(DATA_AGE);
    }

    public boolean isLocked() {
        return getAge() >= getTelegraphTicks();
    }

    @Override
    public void tick() {
        super.tick();
        int age = getAge() + 1;
        this.entityData.set(DATA_AGE, age);

        int telegraph = getTelegraphTicks();
        int total = telegraph + getDurationTicks();
        float radius = getRadius();

        if (this.level().isClientSide() || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Shatter immediately if hit by an active Disturb Magic pulse
        List<DisturbMagicEntity> disturbs = serverLevel.getEntitiesOfClass(
                DisturbMagicEntity.class,
                this.getBoundingBox().inflate(18.0D),
                d -> {
                    if (!d.isAlive() || d.isCharging()) return false;
                    float currentRadius = d.getMaxRadius() * Math.min(1.0F, (d.getPulseAge() + 1) / 16.0F) + 1.2F;
                    return d.distanceToSqr(this) <= (double) currentRadius * currentRadius;
                }
        );
        if (!disturbs.isEmpty()) {
            shatter(serverLevel);
            return;
        }

        if (age < telegraph) {
            if (age == 1) {
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.9F, 1.35F);
            }
            if (age % 3 == 0) {
                for (int i = 0; i < 8; i++) {
                    double a = (Math.PI * 2.0D * i) / 8.0D;
                    serverLevel.sendParticles(ParticleTypes.END_ROD,
                            this.getX() + Math.cos(a) * radius,
                            this.getY() + 0.15D,
                            this.getZ() + Math.sin(a) * radius,
                            1, 0.0D, 0.05D, 0.0D, 0.0D);
                }
            }
        } else if (age == telegraph) {
            lockSnare(serverLevel, radius);
        } else if (age <= total) {
            maintainSnare(serverLevel, radius, (age - telegraph) % 15 == 0);
        } else {
            this.discard();
        }
    }

    private void lockSnare(ServerLevel serverLevel, float radius) {
        LivingEntity owner = resolveOwner(serverLevel);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.HOSTILE, 1.0F, 0.85F);
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.9D, this.getZ(),
                20, radius * 0.45D, 0.5D, radius * 0.45D, 0.1D);

        AABB area = this.getBoundingBox().inflate(radius, 2.2D, radius);
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e ->
                isValidTarget(e, owner));
        double maxDistSqr = radius * radius;
        for (LivingEntity victim : victims) {
            double dx = victim.getX() - this.getX();
            double dz = victim.getZ() - this.getZ();
            if (dx * dx + dz * dz <= maxDistSqr) {
                victim.hurt(this.damageSources().indirectMagic(this, owner), this.impactDamage);
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
            }
        }
    }

    private void maintainSnare(ServerLevel serverLevel, float radius, boolean applyPulseDamage) {
        LivingEntity owner = resolveOwner(serverLevel);
        AABB area = this.getBoundingBox().inflate(radius, 2.2D, radius);
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e ->
                isValidTarget(e, owner));
        double maxDistSqr = radius * radius;
        for (LivingEntity victim : victims) {
            double dx = victim.getX() - this.getX();
            double dz = victim.getZ() - this.getZ();
            double distSqr = dx * dx + dz * dz;
            if (distSqr <= maxDistSqr) {
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 2, false, false, true));
                // Pull slightly back toward center if pushing against the inner edge of the cage
                if (distSqr > (radius * 0.55F) * (radius * 0.55F)) {
                    Vec3 pull = new Vec3(-dx, 0.0D, -dz).normalize().scale(0.11D);
                    victim.push(pull.x, 0.0D, pull.z);
                    victim.hurtMarked = true;
                }
                if (applyPulseDamage) {
                    victim.hurt(this.damageSources().indirectMagic(this, owner), 1.5F);
                }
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

    private void shatter(ServerLevel serverLevel) {
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.9F, 1.3F);
        serverLevel.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 0.9D, this.getZ(),
                18, 0.6D, 0.6D, 0.6D, 0.12D);
        this.discard();
    }

    @Nullable
    private LivingEntity resolveOwner(ServerLevel serverLevel) {
        if (this.ownerUuid == null) return null;
        Entity e = serverLevel.getEntity(this.ownerUuid);
        return e instanceof LivingEntity le ? le : null;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Age")) this.entityData.set(DATA_AGE, tag.getInt("Age"));
        if (tag.contains("TelegraphTicks")) this.entityData.set(DATA_TELEGRAPH_TICKS, tag.getInt("TelegraphTicks"));
        if (tag.contains("DurationTicks")) this.entityData.set(DATA_DURATION_TICKS, tag.getInt("DurationTicks"));
        if (tag.contains("Radius")) this.entityData.set(DATA_RADIUS, tag.getFloat("Radius"));
        if (tag.contains("ImpactDamage")) this.impactDamage = tag.getFloat("ImpactDamage");
        if (tag.hasUUID("OwnerUUID")) this.ownerUuid = tag.getUUID("OwnerUUID");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", getAge());
        tag.putInt("TelegraphTicks", getTelegraphTicks());
        tag.putInt("DurationTicks", getDurationTicks());
        tag.putFloat("Radius", getRadius());
        tag.putFloat("ImpactDamage", this.impactDamage);
        if (this.ownerUuid != null) {
            tag.putUUID("OwnerUUID", this.ownerUuid);
        }
    }
}
