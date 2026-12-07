package com.mushokucraft.magic.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Tectonic Cataclysm (King-Tier Earth Magic).
 * Unleashes expanding seismic shockwaves that erupt stone spires,
 * launch enemies skyward, and crush them with overwhelming earth pressure.
 */
public class TectonicCataclysmEntity extends AbstractMagicProjectileEntity {

    private int ageTicks = 0;
    private final Set<UUID> hitEntities = new HashSet<>();

    public TectonicCataclysmEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public TectonicCataclysmEntity(Level level, LivingEntity shooter) {
        super(ModEntities.TECTONIC_CATACLYSM.get(), level, shooter);
        this.setNoGravity(true);
        Vec3 target = KingSpellHelper.resolveTargetGroundPos(shooter, level, MushokuConfig.TECTONIC_CATACLYSM_RANGE.get());
        this.setPos(target.x, target.y, target.z);
    }

    @Override
    public MagicSchool getMagicSchool() {
        return MagicSchool.EARTH;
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
        double maxRadius = MushokuConfig.TECTONIC_CATACLYSM_RADIUS.get() * (1.0 + (charge - 1.0) * 0.25);

        if (ageTicks == 1 || ageTicks == 10 || ageTicks == 20) {
            double waveRatio = ageTicks == 1 ? 0.35 : (ageTicks == 10 ? 0.7 : 1.0);
            double waveRadius = maxRadius * waveRatio;
            spawnShockwaveRing(serverLevel, waveRadius);
            applySeismicDamage(serverLevel, waveRadius, charge);
        }

        if (ageTicks >= 32) {
            this.discard();
        }
    }

    private void spawnShockwaveRing(ServerLevel level, double radius) {
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2.2f, 0.5f);
        BlockParticleOption rockParticle = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState());
        int points = 28;
        for (int i = 0; i < points; i++) {
            double a = (Math.PI * 2.0 * i) / points;
            double px = this.getX() + Math.cos(a) * radius;
            double pz = this.getZ() + Math.sin(a) * radius;
            level.sendParticles(rockParticle, px, this.getY() + 0.5, pz, 8, 0.3, 1.4, 0.3, 0.25);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, this.getY() + 0.4, pz, 2, 0.2, 0.5, 0.2, 0.03);
        }
    }

    private void applySeismicDamage(ServerLevel level, double radius, float charge) {
        Entity owner = this.getOwner();
        float damage = MushokuConfig.TECTONIC_CATACLYSM_DAMAGE.get().floatValue() * charge;
        DamageSource src = KingSpellHelper.magicDamage(level, this, owner);

        AABB box = new AABB(this.getX() - radius, this.getY() - 3.0, this.getZ() - radius,
                this.getX() + radius, this.getY() + 6.0, this.getZ() + radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box,
                e -> KingSpellHelper.isValidHostileTarget(e, owner))) {
            if (hitEntities.add(target.getUUID())) {
                target.hurt(src, damage);
                target.setDeltaMovement(target.getDeltaMovement().x, 0.95, target.getDeltaMovement().z);
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
                target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 120, 2));
            }
        }
    }
}
