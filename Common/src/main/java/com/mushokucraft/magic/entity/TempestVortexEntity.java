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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Tempest Vortex (King-Tier Wind Magic).
 * Summons a razor-sharp vacuum maelstrom that pulls enemies inward, shreds them
 * with wind blades, and ends in a violent atmospheric implosion.
 */
public class TempestVortexEntity extends AbstractMagicProjectileEntity {

    private int ageTicks = 0;

    public TempestVortexEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public TempestVortexEntity(Level level, LivingEntity shooter) {
        super(ModEntities.TEMPEST_VORTEX.get(), level, shooter);
        this.setNoGravity(true);
        Vec3 target = KingSpellHelper.resolveTargetGroundPos(shooter, level, MushokuConfig.TEMPEST_VORTEX_RANGE.get());
        this.setPos(target.x, target.y + 1.0, target.z);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.WIND;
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

        float charge = Math.max(1.0f, this.getChargeScale());
        double radius = MushokuConfig.TEMPEST_VORTEX_RADIUS.get() * (1.0 + (charge - 1.0) * 0.25);
        Entity owner = this.getOwner();

        // Visual vortex spiral
        for (int i = 0; i < 12; i++) {
            double h = (i / 12.0) * 8.0;
            double r = 1.0 + (i / 12.0) * (radius * 0.45);
            double a = ageTicks * 0.45 + i * 0.7;
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.getX() + Math.cos(a) * r,
                    this.getY() + h,
                    this.getZ() + Math.sin(a) * r,
                    1, 0.1, 0.1, 0.1, 0.02);
        }

        if (ageTicks % 15 == 1) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, 1.5f, 1.3f);
        }

        AABB box = new AABB(this.getX() - radius, this.getY() - 4.0, this.getZ() - radius,
                this.getX() + radius, this.getY() + 10.0, this.getZ() + radius);

        // Pull and shred enemies
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, box,
                e -> KingSpellHelper.isValidHostileTarget(e, owner));
        DamageSource src = KingSpellHelper.magicDamage(serverLevel, this, owner);
        float sliceDmg = MushokuConfig.TEMPEST_VORTEX_SLICE_DAMAGE.get().floatValue() * charge;

        for (LivingEntity target : targets) {
            Vec3 pull = this.position().subtract(target.position());
            double dist = Math.max(0.5, pull.length());
            Vec3 pullDir = pull.normalize().scale(Math.min(0.45, 2.2 / dist));
            target.setDeltaMovement(target.getDeltaMovement().scale(0.6).add(pullDir.x, 0.08, pullDir.z));
            target.hurtMarked = true;

            if (ageTicks % 10 == 0) {
                target.hurt(src, sliceDmg);
                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(),
                        1, 0.2, 0.2, 0.2, 0.0);
            }
        }

        // Deflect/destroy hostile projectiles
        for (Projectile proj : serverLevel.getEntitiesOfClass(Projectile.class, box, p -> p != this && p.getOwner() != owner)) {
            proj.discard();
        }

        if (ageTicks >= 70) {
            float implosionDmg = MushokuConfig.TEMPEST_VORTEX_IMPLOSION_DAMAGE.get().floatValue() * charge;
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0, this.getZ(),
                    2, 1.0, 1.0, 1.0, 0.0);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2.5f, 1.2f);
            for (LivingEntity target : targets) {
                target.hurt(src, implosionDmg);
                Vec3 fling = target.position().subtract(this.position()).normalize().scale(1.6);
                target.setDeltaMovement(fling.x, 0.75, fling.z);
                target.hurtMarked = true;
            }
            this.discard();
        }
    }
}
