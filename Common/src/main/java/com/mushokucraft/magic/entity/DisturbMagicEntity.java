package com.mushokucraft.magic.entity;

import com.mushokucraft.accessory.AccessoryHelper;
import com.mushokucraft.block.entity.MagicCircleBlockEntity;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.init.ModDamageTypes;
import com.mushokucraft.init.ModEffects;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.LearningManager;
import com.mushokucraft.magic.MagicSchool;
import com.mushokucraft.magic.ServerCastManager;
import com.mushokucraft.magic.ServerChargeManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Disturb Magic (Ranma / Anti-Magic Disruption).
 * Releases an expanding violet-gold mana interference pulse that interrupts active spellcasting,
 * shatters hostile magic projectiles and barriers, strips beneficial buffs, and inflicts Mana Burnout.
 */
public class DisturbMagicEntity extends AbstractMagicProjectileEntity {

    private static final EntityDataAccessor<Float> DATA_MAX_RADIUS =
            SynchedEntityData.defineId(DisturbMagicEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_PULSE_AGE =
            SynchedEntityData.defineId(DisturbMagicEntity.class, EntityDataSerializers.INT);

    private static final int MAX_PULSE_TICKS = 16;
    private final Set<UUID> disruptedEntities = new HashSet<>();
    private boolean triggered = false;
    private float maxRadius = 10.0f;

    public DisturbMagicEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public DisturbMagicEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.DISTURB_MAGIC.get(), pLevel, pShooter);
        this.setNoGravity(true);
        this.setPos(pShooter.getX(), pShooter.getY() + 1.0, pShooter.getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_MAX_RADIUS, 10.0f);
        pBuilder.define(DATA_PULSE_AGE, 0);
    }

    public float getMaxRadius() {
        return this.entityData.get(DATA_MAX_RADIUS);
    }

    public int getPulseAge() {
        return this.entityData.get(DATA_PULSE_AGE);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.BARRIER;
    }

    @Override
    protected boolean customTickLogic() {
        return true;
    }

    private void triggerPulse() {
        if (this.triggered) return;
        this.triggered = true;

        LivingEntity owner = (LivingEntity) this.getOwner();
        float schoolMastery = 0.0f;
        if (owner instanceof ServerPlayer sp) {
            PlayerMasteryData data = PlayerMasteryProvider.get(sp);
            if (data != null) {
                schoolMastery = data.getSchoolMastery(MagicSchool.BARRIER);
            }
        }

        float charge = Math.max(1.0f, this.getChargeScale());
        this.maxRadius = MushokuConfig.DISTURB_MAGIC_RADIUS.get().floatValue()
                * (1.0f + schoolMastery * 0.3f)
                * (1.0f + (charge - 1.0f) * 0.35f);
        this.entityData.set(DATA_MAX_RADIUS, this.maxRadius);
        this.entityData.set(DATA_PULSE_AGE, 0);

        if (owner != null) {
            this.setPos(owner.getX(), owner.getY() + 1.0, owner.getZ());
        }

        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.4f, 1.35f);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1.2f, 0.75f);
            sl.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0);

            // Disrupt active Magic Circle barriers nearby
            int blockR = Math.min(14, (int) Math.ceil(this.maxRadius));
            BlockPos center = this.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-blockR, -4, -blockR), center.offset(blockR, 4, blockR))) {
                if (sl.getBlockEntity(pos) instanceof MagicCircleBlockEntity circleBE && circleBE.isBarrierActive()) {
                    if (owner == null || !owner.getUUID().equals(circleBE.getOwnerUUID())) {
                        circleBE.damageBarrier(80.0f, owner);
                        sl.sendParticles(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                                15, 0.4, 0.4, 0.4, 0.1);
                    }
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isCharging()) {
            if (this.getOwner() instanceof LivingEntity owner && owner.isAlive()) {
                Vec3 pos = owner.getEyePosition().add(owner.getLookAngle().scale(0.9));
                this.setPos(pos.x, pos.y - 0.1, pos.z);
                this.setDeltaMovement(Vec3.ZERO);
                if (this.level().isClientSide && this.tickCount % 2 == 0) {
                    this.level().addParticle(ParticleTypes.WITCH,
                            pos.x + (this.random.nextDouble() - 0.5) * 0.5,
                            pos.y + (this.random.nextDouble() - 0.5) * 0.5,
                            pos.z + (this.random.nextDouble() - 0.5) * 0.5,
                            0, 0.02, 0);
                }
            } else if (!this.level().isClientSide) {
                this.discard();
            }
            return;
        }

        if (this.level().isClientSide) {
            int age = getPulseAge();
            float r = getMaxRadius() * Math.min(1.0f, (age + 1) / (float) MAX_PULSE_TICKS);
            for (int i = 0; i < 6; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                double px = this.getX() + Math.cos(angle) * r;
                double pz = this.getZ() + Math.sin(angle) * r;
                this.level().addParticle(ParticleTypes.WITCH, px, this.getY() + (this.random.nextDouble() - 0.5) * 1.2, pz, 0, 0.03, 0);
                if (i % 2 == 0) {
                    this.level().addParticle(ParticleTypes.WAX_ON, px, this.getY(), pz, 0, 0.02, 0);
                }
            }
            return;
        }

        if (!this.triggered) {
            triggerPulse();
        }

        int age = getPulseAge() + 1;
        this.entityData.set(DATA_PULSE_AGE, age);

        ServerLevel sl = (ServerLevel) this.level();
        float currentRadius = this.maxRadius * Math.min(1.0f, age / (float) MAX_PULSE_TICKS);
        AABB box = this.getBoundingBox().inflate(currentRadius, currentRadius * 0.65 + 2.0, currentRadius);
        Entity owner = this.getOwner();

        // 1. Disintegrate hostile magic projectiles, domes, and ranged projectiles
        List<Entity> entities = sl.getEntities(this, box, e -> e != owner && e.isAlive());
        for (Entity target : entities) {
            if (target.position().distanceTo(this.position()) > currentRadius + 1.0) continue;

            if (target instanceof RunicBulwarkEntity bulwark && bulwark.getOwner() != owner) {
                bulwark.shatterFromDisturb(sl);
                continue;
            }
            if (target instanceof SanctuaryDomeEntity dome && dome.getOwner() != owner) {
                dome.shatterFromDisturb(sl);
                continue;
            }
            if (target instanceof AbsoluteBastionEntity bastion && bastion.getOwner() != owner) {
                bastion.shatterFromDisturb(sl);
                continue;
            }
            if (target instanceof Projectile proj && proj.getOwner() != owner && !(proj instanceof DisturbMagicEntity)) {
                sl.sendParticles(ParticleTypes.WITCH, proj.getX(), proj.getY(), proj.getZ(),
                        10, 0.25, 0.25, 0.25, 0.08);
                sl.playSound(null, proj.getX(), proj.getY(), proj.getZ(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7f, 1.5f);
                proj.discard();
                continue;
            }

            // 2. Disrupt living casters & enemies once per pulse
            if (target instanceof LivingEntity living && !this.disruptedEntities.contains(living.getUUID())) {
                if (owner instanceof LivingEntity livingOwner && living.isAlliedTo(livingOwner)) {
                    continue;
                }
                this.disruptedEntities.add(living.getUUID());
                disruptLivingTarget(sl, living, owner);
            }
        }

        if (age >= MAX_PULSE_TICKS) {
            this.discard();
        }
    }

    private void disruptLivingTarget(ServerLevel sl, LivingEntity target, Entity owner) {
        boolean wasDisrupted = false;

        if (target instanceof ServerPlayer targetPlayer) {
            if (ServerCastManager.disturbCast(targetPlayer, owner)) {
                wasDisrupted = true;
            }
            if (ServerChargeManager.disturbCharge(targetPlayer)) {
                wasDisrupted = true;
            }
            LearningManager.cancelLearning(targetPlayer);
        }

        if (AegisWardEntity.shatterWard(target)) {
            wasDisrupted = true;
        }

        // Strip beneficial potion/magic effects
        List<MobEffectInstance> toRemove = new ArrayList<>();
        for (MobEffectInstance inst : target.getActiveEffects()) {
            if (inst.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL) {
                toRemove.add(inst);
            }
        }
        for (MobEffectInstance inst : toRemove) {
            target.removeEffect(inst.getEffect());
            wasDisrupted = true;
        }

        int burnoutTicks = MushokuConfig.DISTURB_MAGIC_BURNOUT_TICKS.get();
        target.addEffect(new MobEffectInstance(ModEffects.holder(ModEffects.MANA_BURNOUT), burnoutTicks, 0, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, burnoutTicks, 0, false, true, true));

        boolean isMagicalMob = target instanceof Witch || target instanceof Evoker || target instanceof Blaze
                || target instanceof Guardian || target instanceof EnderMan;
        float baseShock = MushokuConfig.DISTURB_MAGIC_SHOCK_DAMAGE.get().floatValue();
        float finalDmg = AccessoryHelper.applyMagicDamageBonus(owner, MagicSchool.BARRIER,
                (wasDisrupted || isMagicalMob) ? baseShock * 1.75f : baseShock);

        DamageSource src = new DamageSource(
                sl.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.MAGIC),
                this, owner
        );
        target.hurt(src, finalDmg);

        sl.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                18, 0.4, 0.5, 0.4, 0.12);
        sl.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 0.9f, 1.4f);
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (!this.level().isClientSide) {
            triggerPulse();
        }
    }
}
