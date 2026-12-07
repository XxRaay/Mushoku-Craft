package com.mushokucraft.entity;

import com.mushokucraft.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * Thrown smoke bomb canister that travels up to 5 blocks and erupts into a dense smoke screen.
 */
public class NorthGodSmokeBombEntity extends ThrowableItemProjectile {

    private int flightTicks = 0;
    private static final int MAX_FLIGHT_TICKS = 8; // approx 5 blocks flight at velocity 0.85
    private java.util.UUID shooterUUID;
    private LivingEntity shooterEntity;

    public NorthGodSmokeBombEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public NorthGodSmokeBombEntity(Level level, LivingEntity shooter) {
        super(ModEntities.NORTH_GOD_SMOKE_BOMB.get(), shooter, level);
        if (shooter != null) {
            this.shooterEntity = shooter;
            this.shooterUUID = shooter.getUUID();
        }
    }

    @Override
    protected Item getDefaultItem() {
        return Items.FIREWORK_STAR;
    }

    @Override
    public void tick() {
        super.tick();

        flightTicks++;
        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    this.getX(), this.getY(), this.getZ(), 0.0, 0.02, 0.0);
            this.level().addParticle(ParticleTypes.SMOKE,
                    this.getX(), this.getY(), this.getZ(), 0.0, 0.01, 0.0);
        } else {
            if (flightTicks >= MAX_FLIGHT_TICKS) {
                detonate();
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            detonate();
        }
    }

    private void detonate() {
        Level level = this.level();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
                    this.getX(), this.getY(), this.getZ(), 20, 0.5, 0.5, 0.5, 0.15);
            serverLevel.sendParticles(ParticleTypes.POOF,
                    this.getX(), this.getY(), this.getZ(), 15, 0.3, 0.3, 0.3, 0.1);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0f, 1.5f);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.2f, 0.8f);

            NorthGodSmokeCloudEntity cloud = new NorthGodSmokeCloudEntity(level, this.getX(), this.getY(), this.getZ());
            LivingEntity owner = this.shooterEntity != null ? this.shooterEntity : (this.getOwner() instanceof LivingEntity living ? living : null);
            if (owner != null) {
                cloud.setOwner(owner);
            } else if (this.shooterUUID != null) {
                cloud.setOwnerUUID(this.shooterUUID);
            }
            level.addFreshEntity(cloud);
        }
        this.discard();
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FlightTicks", this.flightTicks);
        if (this.shooterUUID != null) {
            tag.putUUID("ShooterUUID", this.shooterUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.flightTicks = tag.getInt("FlightTicks");
        if (tag.hasUUID("ShooterUUID")) {
            this.shooterUUID = tag.getUUID("ShooterUUID");
        }
    }
}
