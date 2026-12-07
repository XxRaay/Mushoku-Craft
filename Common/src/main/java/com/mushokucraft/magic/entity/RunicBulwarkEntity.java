package com.mushokucraft.magic.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Runic Bulwark (Intermediate Barrier Magic).
 * Manifests a solid golden runic barrier wall in front of the caster that intercepts
 * enemy projectiles and blocks hostile mobs while allowing the caster to pass freely.
 */
public class RunicBulwarkEntity extends AbstractMagicProjectileEntity {

    private static final EntityDataAccessor<Float> DATA_WALL_YAW =
            SynchedEntityData.defineId(RunicBulwarkEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEALTH_RATIO =
            SynchedEntityData.defineId(RunicBulwarkEntity.class, EntityDataSerializers.FLOAT);

    private float wallHealth = 45.0f;
    private float maxWallHealth = 45.0f;
    private int activeTicks = 0;
    private int maxDurationTicks = 300;
    private boolean deployed = false;

    public RunicBulwarkEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public RunicBulwarkEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.RUNIC_BULWARK.get(), pLevel, pShooter);
        this.setNoGravity(true);
        positionInFrontOfCaster(pShooter, pLevel);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_WALL_YAW, 0.0f);
        pBuilder.define(DATA_HEALTH_RATIO, 1.0f);
    }

    public float getWallYaw() {
        return this.entityData.get(DATA_WALL_YAW);
    }

    public float getHealthRatio() {
        return this.entityData.get(DATA_HEALTH_RATIO);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.BARRIER;
    }

    @Override
    protected boolean customTickLogic() {
        return true;
    }

    private void positionInFrontOfCaster(LivingEntity caster, Level level) {
        Vec3 look = caster.getLookAngle();
        Vec3 horiz = new Vec3(look.x, 0.0, look.z);
        if (horiz.lengthSqr() < 1.0E-4) {
            horiz = new Vec3(0.0, 0.0, 1.0);
        } else {
            horiz = horiz.normalize();
        }
        Vec3 target = caster.position().add(horiz.scale(2.6));
        Vec3 start = target.add(0.0, 2.5, 0.0);
        Vec3 end = target.add(0.0, -4.0, 0.0);
        HitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        double groundY = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation().y : caster.getY();
        this.setPos(target.x, groundY, target.z);
        this.entityData.set(DATA_WALL_YAW, caster.getYRot());
        this.setYRot(caster.getYRot());
    }

    private void deployWall() {
        if (this.deployed) return;
        this.deployed = true;

        float schoolMastery = 0.0f;
        if (this.getOwner() instanceof ServerPlayer sp) {
            PlayerMasteryData data = PlayerMasteryProvider.get(sp);
            if (data != null) {
                schoolMastery = data.getSchoolMastery(MagicSchool.BARRIER);
            }
        }
        float charge = Math.max(1.0f, this.getChargeScale());
        float mult = 1.0f + (charge - 1.0f) * 0.6f;
        this.maxWallHealth = MushokuConfig.RUNIC_BULWARK_HEALTH.get().floatValue() * (1.0f + schoolMastery * 0.5f) * mult;
        this.wallHealth = this.maxWallHealth;
        this.maxDurationTicks = (int) (MushokuConfig.RUNIC_BULWARK_DURATION_TICKS.get() * (1.0f + (charge - 1.0f) * 0.35f));
        this.entityData.set(DATA_HEALTH_RATIO, 1.0f);

        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(null, this.getX(), this.getY() + 1.0, this.getZ(),
                    SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.55f, 1.6f);
            sl.playSound(null, this.getX(), this.getY() + 1.0, this.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.1f, 0.9f);
            sl.sendParticles(ParticleTypes.WAX_ON, this.getX(), this.getY() + 1.2, this.getZ(),
                    24, 1.1, 0.9, 1.1, 0.1);
        }
    }

    public void shatterFromDisturb(ServerLevel sl) {
        sl.playSound(null, this.getX(), this.getY() + 1.0, this.getZ(),
                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.3f, 0.85f);
        sl.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 1.2, this.getZ(),
                25, 1.2, 0.9, 1.2, 0.12);
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isCharging()) {
            if (this.getOwner() instanceof LivingEntity owner && owner.isAlive()) {
                positionInFrontOfCaster(owner, this.level());
                this.setDeltaMovement(Vec3.ZERO);
            } else if (!this.level().isClientSide) {
                this.discard();
            }
            return;
        }

        if (this.level().isClientSide) {
            if (this.tickCount % 6 == 0) {
                this.level().addParticle(ParticleTypes.WAX_ON,
                        this.getX() + (this.random.nextDouble() - 0.5) * 2.2,
                        this.getY() + 0.3 + this.random.nextDouble() * 2.0,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 2.2,
                        0, 0.02, 0);
            }
            return;
        }

        if (!this.deployed) {
            deployWall();
        }

        this.activeTicks++;
        if (this.activeTicks >= this.maxDurationTicks || this.wallHealth <= 0.0f) {
            this.discard();
            return;
        }

        ServerLevel sl = (ServerLevel) this.level();
        float scale = 1.0f + (Math.max(1.0f, this.getChargeScale()) - 1.0f) * 0.35f;
        double halfWidth = 1.65 * scale;
        double height = 2.6 * scale;
        double thickness = 0.85;

        double yawRad = Math.toRadians(getWallYaw());
        // Local wall normal points forward along yaw; right vector is perpendicular
        Vec3 forward = new Vec3(-Math.sin(yawRad), 0.0, Math.cos(yawRad)).normalize();
        Vec3 right = new Vec3(forward.z, 0.0, -forward.x).normalize();

        AABB searchBox = new AABB(
                this.getX() - halfWidth - 1.0, this.getY() - 0.3, this.getZ() - halfWidth - 1.0,
                this.getX() + halfWidth + 1.0, this.getY() + height + 0.5, this.getZ() + halfWidth + 1.0
        );

        // 1. Block incoming hostile projectiles
        List<Projectile> projectiles = sl.getEntitiesOfClass(Projectile.class, searchBox,
                p -> p != this && p.isAlive() && p.getOwner() != this.getOwner());
        for (Projectile proj : projectiles) {
            if (isPointInsideWallPlane(proj.position(), forward, right, halfWidth, height, thickness)) {
                float speed = (float) proj.getDeltaMovement().length();
                float dmg = Math.max(2.0f, speed * 4.5f);
                damageWall(sl, dmg, proj.position());
                proj.discard();
            }
        }

        // 2. Physically repel hostile mobs trying to cross the barrier plane
        List<LivingEntity> mobs = sl.getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != this.getOwner() && e.isAlive() && (this.getOwner() == null || !e.isAlliedTo(this.getOwner())));
        for (LivingEntity enemy : mobs) {
            Vec3 center = enemy.position().add(0.0, enemy.getBbHeight() * 0.5, 0.0);
            if (isPointInsideWallPlane(center, forward, right, halfWidth + 0.35, height + 0.4, thickness + 0.45)) {
                Vec3 rel = enemy.position().subtract(this.position());
                double signedForward = rel.dot(forward);
                Vec3 pushDir = signedForward >= 0 ? forward : forward.scale(-1.0);
                enemy.setDeltaMovement(pushDir.x * 0.65, Math.max(0.08, enemy.getDeltaMovement().y), pushDir.z * 0.65);
                enemy.hasImpulse = true;
                if (this.activeTicks % 10 == 0) {
                    sl.sendParticles(ParticleTypes.WAX_ON, enemy.getX(), enemy.getY() + 1.0, enemy.getZ(),
                            4, 0.25, 0.25, 0.25, 0.05);
                }
            }
        }
    }

    private boolean isPointInsideWallPlane(Vec3 pos, Vec3 forward, Vec3 right, double halfWidth, double height, double halfThick) {
        double dy = pos.y - this.getY();
        if (dy < -0.3 || dy > height) {
            return false;
        }
        Vec3 rel = new Vec3(pos.x - this.getX(), 0.0, pos.z - this.getZ());
        double alongWidth = Math.abs(rel.dot(right));
        double alongThick = Math.abs(rel.dot(forward));
        return alongWidth <= halfWidth && alongThick <= halfThick;
    }

    private void damageWall(ServerLevel sl, float dmg, Vec3 impactPos) {
        this.wallHealth = Math.max(0.0f, this.wallHealth - dmg);
        this.entityData.set(DATA_HEALTH_RATIO, Math.max(0.0f, this.wallHealth / Math.max(1.0f, this.maxWallHealth)));
        sl.playSound(null, impactPos.x, impactPos.y, impactPos.z,
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 1.25f);
        sl.sendParticles(ParticleTypes.ENCHANTED_HIT, impactPos.x, impactPos.y, impactPos.z,
                10, 0.2, 0.2, 0.2, 0.08);
        if (this.wallHealth <= 0.0f) {
            sl.playSound(null, this.getX(), this.getY() + 1.0, this.getZ(),
                    SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2f, 1.1f);
            this.discard();
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (!this.level().isClientSide) {
            deployWall();
        }
    }
}
