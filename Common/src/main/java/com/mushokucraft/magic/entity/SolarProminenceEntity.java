package com.mushokucraft.magic.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Solar Prominence (King-Tier Fire Magic).
 * Compresses extreme heat into a miniature solar core that detonates in a
 * thermobaric blast and leaves a scorching plasma zone.
 */
public class SolarProminenceEntity extends AbstractMagicProjectileEntity {

    private int ageTicks = 0;
    private boolean detonated = false;

    public SolarProminenceEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public SolarProminenceEntity(Level level, LivingEntity shooter) {
        super(ModEntities.SOLAR_PROMINENCE.get(), level, shooter);
        this.setNoGravity(true);
        Vec3 target = KingSpellHelper.resolveTargetGroundPos(shooter, level, MushokuConfig.SOLAR_PROMINENCE_RANGE.get());
        this.setPos(target.x, target.y + 1.5, target.z);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.FIRE;
    }

    @Override
    protected boolean customTickLogic() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) this.level();
        ageTicks++;

        if (ageTicks < 20) {
            double t = ageTicks / 20.0;
            serverLevel.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(),
                    16, 0.8 * t, 0.8 * t, 0.8 * t, 0.04);
            serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(),
                    4, 0.3, 0.3, 0.3, 0.02);
            if (ageTicks == 1) {
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.BLAZE_AMBIENT, SoundSource.PLAYERS, 2.0f, 0.6f);
            }
            return;
        }

        if (!detonated) {
            detonated = true;
            detonate(serverLevel);
        }

        float charge = Math.max(1.0f, this.getChargeScale());
        double radius = MushokuConfig.SOLAR_PROMINENCE_RADIUS.get() * (1.0 + (charge - 1.0) * 0.2);

        if (ageTicks % 15 == 0) {
            Entity owner = this.getOwner();
            DamageSource src = KingSpellHelper.magicDamage(serverLevel, this, owner);
            float dot = MushokuConfig.SOLAR_PROMINENCE_DOT_DAMAGE.get().floatValue() * charge;
            AABB box = new AABB(this.getX() - radius, this.getY() - 3.0, this.getZ() - radius,
                    this.getX() + radius, this.getY() + 5.0, this.getZ() + radius);
            for (LivingEntity e : serverLevel.getEntitiesOfClass(LivingEntity.class, box,
                    t -> KingSpellHelper.isValidHostileTarget(t, owner))) {
                e.hurt(src, dot);
                e.igniteForSeconds(4);
            }
        }

        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() - 0.5, this.getZ(),
                8, radius * 0.45, 0.3, radius * 0.45, 0.02);

        if (ageTicks >= 80) {
            this.discard();
        }
    }

    private void detonate(ServerLevel level) {
        float charge = Math.max(1.0f, this.getChargeScale());
        double radius = MushokuConfig.SOLAR_PROMINENCE_RADIUS.get() * (1.0 + (charge - 1.0) * 0.25);
        float damage = MushokuConfig.SOLAR_PROMINENCE_DAMAGE.get().floatValue() * charge;
        Entity owner = this.getOwner();

        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY(), this.getZ(), 4, 1.5, 1.0, 1.5, 0.0);
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 140, 2.5, 2.0, 2.5, 0.28);
        level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY(), this.getZ(), 40, 2.0, 1.0, 2.0, 0.15);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 3.0f, 0.65f);

        AABB box = new AABB(this.getX() - radius, this.getY() - 4.0, this.getZ() - radius,
                this.getX() + radius, this.getY() + 6.0, this.getZ() + radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> KingSpellHelper.isValidHostileTarget(e, owner));
        DamageSource src = KingSpellHelper.magicDamage(level, this, owner);

        for (LivingEntity target : targets) {
            target.hurt(src, damage);
            target.igniteForSeconds(8);
            Vec3 push = target.position().subtract(this.position()).normalize().scale(1.1);
            target.push(push.x, 0.45, push.z);
        }
    }
}
