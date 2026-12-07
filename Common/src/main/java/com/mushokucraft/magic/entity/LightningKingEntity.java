package com.mushokucraft.magic.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * Lightning (King-Tier Water Magic / 豪雷).
 * Compresses storm energy into a focused point and unleashes a devastating
 * high-voltage strike with chain-lightning arcs and paralysis.
 */
public class LightningKingEntity extends AbstractMagicProjectileEntity {

    private int ageTicks = 0;
    private boolean struck = false;

    public LightningKingEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public LightningKingEntity(Level level, LivingEntity shooter) {
        super(ModEntities.LIGHTNING_KING.get(), level, shooter);
        this.setNoGravity(true);
        Vec3 target = KingSpellHelper.resolveTargetGroundPos(shooter, level, MushokuConfig.LIGHTNING_RANGE.get());
        this.setPos(target.x, target.y, target.z);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.WATER;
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

        if (ageTicks < 14) {
            double progress = ageTicks / 14.0;
            double ringR = (1.0 - progress) * 4.5 + 0.5;
            for (int i = 0; i < 8; i++) {
                double a = (Math.PI * 2.0 * i / 8.0) + ageTicks * 0.35;
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        this.getX() + Math.cos(a) * ringR,
                        this.getY() + 0.4 + progress * 6.0,
                        this.getZ() + Math.sin(a) * ringR,
                        1, 0.05, 0.05, 0.05, 0.02);
            }
            if (ageTicks == 1) {
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.TRIDENT_THUNDER.value(), SoundSource.WEATHER, 1.4f, 1.6f);
            }
            return;
        }

        if (!struck) {
            struck = true;
            executeStrike(serverLevel);
        }

        if (ageTicks >= 24) {
            this.discard();
        }
    }

    private void executeStrike(ServerLevel level) {
        float charge = Math.max(1.0f, this.getChargeScale());
        double radius = MushokuConfig.LIGHTNING_RADIUS.get() * (1.0 + (charge - 1.0) * 0.25);
        float primaryDmg = MushokuConfig.LIGHTNING_DAMAGE.get().floatValue() * charge;
        float chainDmg = MushokuConfig.LIGHTNING_CHAIN_DAMAGE.get().floatValue() * charge;
        Entity owner = this.getOwner();

        LightningBolt visualBolt = EntityType.LIGHTNING_BOLT.create(level);
        if (visualBolt != null) {
            visualBolt.moveTo(this.getX(), this.getY(), this.getZ());
            visualBolt.setVisualOnly(true);
            level.addFreshEntity(visualBolt);
        }

        level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0, this.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.0, this.getZ(), 120, 2.2, 3.0, 2.2, 0.35);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.5, this.getZ(), 45, 2.5, 0.4, 2.5, 0.08);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 3.0f, 0.85f);

        AABB box = new AABB(this.getX() - radius, this.getY() - 4.0, this.getZ() - radius,
                this.getX() + radius, this.getY() + 8.0, this.getZ() + radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> KingSpellHelper.isValidHostileTarget(e, owner));
        targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(this)));

        DamageSource src = KingSpellHelper.magicDamage(level, this, owner);
        int index = 0;
        for (LivingEntity target : targets) {
            double dist = Math.sqrt(target.distanceToSqr(this.getX(), this.getY(), this.getZ()));
            float dmg = (dist <= 4.5) ? primaryDmg : chainDmg;
            target.hurt(src, dmg);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));

            if (index > 0 && index <= 6) {
                spawnChainParticles(level, this.position().add(0, 1.0, 0), target.position().add(0, 1.0, 0));
            }
            index++;
        }
    }

    private void spawnChainParticles(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 diff = to.subtract(from);
        int steps = 10;
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            Vec3 p = from.add(diff.scale(t));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.02);
        }
    }
}
