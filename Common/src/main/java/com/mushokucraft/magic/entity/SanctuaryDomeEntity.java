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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Sanctuary Dome (Advanced Barrier Magic).
 * Deploys a stationary golden hexagonal dome that intercepts hostile projectiles,
 * keeps monsters outside the perimeter, and regenerates allies inside.
 */
public class SanctuaryDomeEntity extends AbstractMagicProjectileEntity {

    private static final EntityDataAccessor<Float> DATA_DOME_RADIUS =
            SynchedEntityData.defineId(SanctuaryDomeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEALTH_RATIO =
            SynchedEntityData.defineId(SanctuaryDomeEntity.class, EntityDataSerializers.FLOAT);

    private float domeHealth = 90.0f;
    private float maxDomeHealth = 90.0f;
    private int activeTicks = 0;
    private int maxDurationTicks = 400;
    private boolean deployed = false;

    public SanctuaryDomeEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public SanctuaryDomeEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.SANCTUARY_DOME.get(), pLevel, pShooter);
        this.setNoGravity(true);
        Vec3 target = calculateTargetPos(pShooter, pLevel, 16.0);
        this.setPos(target.x, target.y, target.z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_DOME_RADIUS, 5.5f);
        pBuilder.define(DATA_HEALTH_RATIO, 1.0f);
    }

    public float getDomeRadius() {
        return this.entityData.get(DATA_DOME_RADIUS);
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

    private Vec3 calculateTargetPos(LivingEntity caster, Level level, double maxRange) {
        Vec3 eyePos = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        // If caster looks sharply downward or is in close quarters, center around caster
        if (look.y < -0.55) {
            return caster.position();
        }
        Vec3 endPos = eyePos.add(look.scale(maxRange));
        HitResult result = level.clip(new ClipContext(eyePos, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 hitPos = result.getLocation();
        HitResult groundResult = level.clip(new ClipContext(hitPos.add(0, 1.0, 0), hitPos.add(0, -16.0, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        return groundResult.getType() == HitResult.Type.BLOCK ? groundResult.getLocation() : caster.position();
    }

    private void deployDome() {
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
        float mult = 1.0f + (charge - 1.0f) * 0.45f;
        float radius = MushokuConfig.SANCTUARY_DOME_RADIUS.get().floatValue() * (1.0f + (charge - 1.0f) * 0.2f);
        this.entityData.set(DATA_DOME_RADIUS, radius);

        this.maxDomeHealth = MushokuConfig.SANCTUARY_DOME_HEALTH.get().floatValue() * (1.0f + schoolMastery * 0.5f) * mult;
        this.domeHealth = this.maxDomeHealth;
        this.maxDurationTicks = (int) (MushokuConfig.SANCTUARY_DOME_DURATION_TICKS.get() * (1.0f + (charge - 1.0f) * 0.35f));
        this.entityData.set(DATA_HEALTH_RATIO, 1.0f);

        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.3f, 1.25f);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.3f, 0.85f);
            sl.sendParticles(ParticleTypes.WAX_ON, this.getX(), this.getY() + 1.0, this.getZ(),
                    35, radius * 0.5, 1.2, radius * 0.5, 0.12);
        }
    }

    public void shatterFromDisturb(ServerLevel sl) {
        sl.playSound(null, this.getX(), this.getY() + 1.0, this.getZ(),
                SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.3f, 0.9f);
        sl.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 1.5, this.getZ(),
                35, 2.0, 1.5, 2.0, 0.15);
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isCharging()) {
            if (this.getOwner() instanceof LivingEntity owner && owner.isAlive()) {
                Vec3 pos = calculateTargetPos(owner, this.level(), 16.0);
                this.setPos(pos.x, pos.y, pos.z);
                this.setDeltaMovement(Vec3.ZERO);
                float previewR = MushokuConfig.SANCTUARY_DOME_RADIUS.get().floatValue() * (1.0f + (this.getChargeScale() - 1.0f) * 0.2f);
                this.entityData.set(DATA_DOME_RADIUS, previewR);
            } else if (!this.level().isClientSide) {
                this.discard();
            }
            return;
        }

        float r = getDomeRadius();

        if (this.level().isClientSide) {
            if (this.tickCount % 4 == 0) {
                double a = this.random.nextDouble() * Math.PI * 2.0;
                double d = this.random.nextDouble() * r * 0.85;
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                        this.getX() + Math.cos(a) * d,
                        this.getY() + 0.3 + this.random.nextDouble() * 1.8,
                        this.getZ() + Math.sin(a) * d,
                        0, 0.03, 0);
            }
            return;
        }

        if (!this.deployed) {
            deployDome();
        }

        this.activeTicks++;
        if (this.activeTicks >= this.maxDurationTicks || this.domeHealth <= 0.0f) {
            this.discard();
            return;
        }

        ServerLevel sl = (ServerLevel) this.level();
        Entity owner = this.getOwner();
        AABB box = this.getBoundingBox().inflate(r + 1.5, r + 1.0, r + 1.5);

        // 1. Intercept hostile projectiles crossing into the dome shell
        List<Projectile> projectiles = sl.getEntitiesOfClass(Projectile.class, box,
                p -> p != this && p.isAlive() && p.getOwner() != owner);
        for (Projectile proj : projectiles) {
            double dist = proj.position().distanceTo(this.position());
            if (dist <= r + 0.65 && proj.getY() >= this.getY() - 0.5) {
                float speed = (float) proj.getDeltaMovement().length();
                float dmg = Math.max(2.0f, speed * 4.0f);
                damageDome(sl, dmg, proj.position());
                proj.discard();
            }
        }

        // 2. Push hostile mobs outside & bless allies inside
        List<LivingEntity> entities = sl.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
        for (LivingEntity living : entities) {
            double dx = living.getX() - this.getX();
            double dz = living.getZ() - this.getZ();
            double horizDist = Math.sqrt(dx * dx + dz * dz);
            double fullDist = living.position().distanceTo(this.position());

            boolean isFriendly = living == owner
                    || (owner != null && living.isAlliedTo(owner))
                    || (living instanceof Player && owner instanceof Player && !sl.getServer().isPvpAllowed());

            if (isFriendly) {
                if (fullDist <= r && this.activeTicks % 20 == 0) {
                    living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 50, 0, false, false, true));
                    living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 50, 0, false, false, true));
                }
            } else {
                if (horizDist <= r + 0.45 && living.getY() <= this.getY() + r + 0.5) {
                    Vec3 out = horizDist > 1.0E-4 ? new Vec3(dx / horizDist, 0.0, dz / horizDist) : new Vec3(1, 0, 0);
                    living.setDeltaMovement(out.x * 0.75, Math.max(0.1, living.getDeltaMovement().y), out.z * 0.75);
                    living.hasImpulse = true;
                    if (this.activeTicks % 12 == 0) {
                        sl.sendParticles(ParticleTypes.WAX_ON, living.getX(), living.getY() + 1.0, living.getZ(),
                                5, 0.2, 0.2, 0.2, 0.05);
                    }
                }
            }
        }
    }

    private void damageDome(ServerLevel sl, float dmg, Vec3 hitPos) {
        this.domeHealth = Math.max(0.0f, this.domeHealth - dmg);
        this.entityData.set(DATA_HEALTH_RATIO, Math.max(0.0f, this.domeHealth / Math.max(1.0f, this.maxDomeHealth)));
        sl.playSound(null, hitPos.x, hitPos.y, hitPos.z,
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 1.15f);
        sl.sendParticles(ParticleTypes.ENCHANTED_HIT, hitPos.x, hitPos.y, hitPos.z,
                10, 0.25, 0.25, 0.25, 0.08);
        if (this.domeHealth <= 0.0f) {
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.3f, 0.9f);
            this.discard();
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (!this.level().isClientSide) {
            deployDome();
        }
    }
}
