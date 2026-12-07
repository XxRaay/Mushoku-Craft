package com.mushokucraft.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEffects;
import com.mushokucraft.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Decoy clone of the player spawned by the North God style ultimate.
 * Replicates player's skin, equipment, and name. Mimics authentic player movements
 * (running, bunny-hopping, retreating, swinging swords without damage).
 * Explodes into a blinding smoke trap when struck.
 */
public class NorthGodCloneEntity extends PathfinderMob {

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(NorthGodCloneEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> DATA_OWNER_NAME =
            SynchedEntityData.defineId(NorthGodCloneEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DATA_IS_SLIM =
            SynchedEntityData.defineId(NorthGodCloneEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> DATA_BEHAVIOR_TYPE =
            SynchedEntityData.defineId(NorthGodCloneEntity.class, EntityDataSerializers.BYTE);

    public static final byte BEHAVIOR_SPRINT_RUSH = 0;
    public static final byte BEHAVIOR_STRAFE_DODGE = 1;
    public static final byte BEHAVIOR_CROUCH_BAIT = 2;
    public static final byte BEHAVIOR_RETREAT_HOP = 3;
    public static final byte BEHAVIOR_ERRATIC_ZIGZAG = 4;

    // Aliases
    public static final byte BEHAVIOR_RUNNER = BEHAVIOR_SPRINT_RUSH;
    public static final byte BEHAVIOR_BUNNY_HOP = BEHAVIOR_STRAFE_DODGE;
    public static final byte BEHAVIOR_RETREAT = BEHAVIOR_RETREAT_HOP;
    public static final byte BEHAVIOR_AGGRESSIVE = BEHAVIOR_CROUCH_BAIT;

    private int remainingLifetime;
    private Vec3 moveDirection = Vec3.ZERO;
    private int actionTimer = 0;
    private int stateDuration = 0;
    private UUID ownerUUID;
    private LivingEntity owner;
    private LivingEntity currentEnemyTarget = null;
    private int targetSearchCooldown = 0;

    public NorthGodCloneEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.remainingLifetime = MushokuConfig.NORTH_GOD_CLONE_LIFETIME_TICKS.get();
        this.setPersistenceRequired();
        this.setCanPickUpLoot(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_OWNER_UUID, Optional.empty());
        builder.define(DATA_OWNER_NAME, "");
        builder.define(DATA_IS_SLIM, false);
        builder.define(DATA_BEHAVIOR_TYPE, BEHAVIOR_SPRINT_RUSH);
    }

    public void setOwner(LivingEntity owner) {
        this.owner = owner;
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
            this.entityData.set(DATA_OWNER_UUID, Optional.of(owner.getUUID()));
            this.entityData.set(DATA_OWNER_NAME, owner.getName().getString());
        }
    }

    public void initFromPlayer(Player player, byte behaviorType, Vec3 direction) {
        this.owner = player;
        this.ownerUUID = player.getUUID();
        this.entityData.set(DATA_OWNER_UUID, Optional.of(player.getUUID()));
        this.entityData.set(DATA_OWNER_NAME, player.getGameProfile().getName());
        this.entityData.set(DATA_BEHAVIOR_TYPE, behaviorType);
        this.moveDirection = direction.normalize();
        this.stateDuration = 12 + this.random.nextInt(14);

        // Check if player uses slim model (Alex) on client or deduce
        this.entityData.set(DATA_IS_SLIM, false);

        // Copy name tag above head
        this.setCustomName(player.getName());
        this.setCustomNameVisible(true);

        // Copy health & max health
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(player.getMaxHealth());
        }
        this.setHealth(player.getHealth());

        // Copy equipment slots
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setItemSlot(slot, player.getItemBySlot(slot).copy());
            this.setDropChance(slot, 0.0f);
        }

        // Match rotation
        float yaw = (float) (Math.atan2(-direction.x, direction.z) * (180.0 / Math.PI));
        this.setYRot(yaw);
        this.setYHeadRot(yaw);
        this.setYBodyRot(yaw);

        // Apply shadow camouflage for semi-transparent shadow stealth (identical to main player)
        this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.mushokucraft.init.ModEffects.holder(com.mushokucraft.init.ModEffects.SHADOW_CAMOUFLAGE),
                this.remainingLifetime + 20, 0, false, false, false));
    }

    public UUID getOwnerUUID() {
        if (this.ownerUUID != null) {
            return this.ownerUUID;
        }
        return this.entityData.get(DATA_OWNER_UUID).orElse(null);
    }

    public LivingEntity getOwner() {
        if (this.owner != null && this.owner.isAlive()) {
            return this.owner;
        }
        UUID uuid = getOwnerUUID();
        if (uuid != null && this.level() instanceof ServerLevel serverLevel) {
            Entity ent = serverLevel.getEntity(uuid);
            if (ent instanceof LivingEntity living) {
                this.owner = living;
                return living;
            }
        }
        return null;
    }

    public String getOwnerName() {
        return this.entityData.get(DATA_OWNER_NAME);
    }

    public boolean isSlim() {
        return this.entityData.get(DATA_IS_SLIM);
    }

    public byte getBehaviorType() {
        return this.entityData.get(DATA_BEHAVIOR_TYPE);
    }

    private LivingEntity findTarget() {
        AABB search = this.getBoundingBox().inflate(16.0, 6.0, 16.0);
        UUID ownerId = getOwnerUUID();
        LivingEntity ownerEntity = getOwner();

        return this.level().getNearestEntity(LivingEntity.class,
                net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat()
                        .selector(e -> e.isAlive()
                                && !(e instanceof NorthGodCloneEntity)
                                && (ownerEntity == null || (e != ownerEntity && !e.isAlliedTo(ownerEntity)))
                                && (ownerId == null || !e.getUUID().equals(ownerId))
                                && (e instanceof Enemy || e instanceof Player)),
                this, this.getX(), this.getY(), this.getZ(), search);
    }

    private void pickNewRandomBehavior() {
        byte next;
        float roll = this.random.nextFloat();
        if (roll < 0.28f) {
            next = BEHAVIOR_SPRINT_RUSH;
            this.stateDuration = 15 + this.random.nextInt(15);
        } else if (roll < 0.52f) {
            next = BEHAVIOR_STRAFE_DODGE;
            this.stateDuration = 12 + this.random.nextInt(16);
        } else if (roll < 0.70f) {
            next = BEHAVIOR_CROUCH_BAIT;
            this.stateDuration = 10 + this.random.nextInt(14);
        } else if (roll < 0.85f) {
            next = BEHAVIOR_RETREAT_HOP;
            this.stateDuration = 12 + this.random.nextInt(14);
        } else {
            next = BEHAVIOR_ERRATIC_ZIGZAG;
            this.stateDuration = 10 + this.random.nextInt(12);
        }
        this.entityData.set(DATA_BEHAVIOR_TYPE, next);
        updateMoveDirectionForBehavior(next);
    }

    private void updateMoveDirectionForBehavior(byte behavior) {
        if (currentEnemyTarget != null && currentEnemyTarget.isAlive()) {
            Vec3 toTarget = currentEnemyTarget.position().subtract(this.position());
            Vec3 flat = new Vec3(toTarget.x, 0, toTarget.z).normalize();
            if (flat.lengthSqr() < 1.0E-4) {
                flat = new Vec3(1, 0, 0);
            }

            if (behavior == BEHAVIOR_SPRINT_RUSH) {
                moveDirection = flat;
            } else if (behavior == BEHAVIOR_STRAFE_DODGE) {
                boolean right = this.random.nextBoolean();
                Vec3 perp = right ? new Vec3(-flat.z, 0, flat.x) : new Vec3(flat.z, 0, -flat.x);
                moveDirection = perp.add(flat.scale((this.random.nextFloat() - 0.4) * 0.4)).normalize();
            } else if (behavior == BEHAVIOR_CROUCH_BAIT) {
                moveDirection = flat.scale(-0.4);
            } else if (behavior == BEHAVIOR_RETREAT_HOP) {
                double angle = (this.random.nextFloat() - 0.5) * 0.8;
                Vec3 away = flat.scale(-1.0);
                moveDirection = new Vec3(
                        away.x * Math.cos(angle) - away.z * Math.sin(angle),
                        0,
                        away.x * Math.sin(angle) + away.z * Math.cos(angle)
                ).normalize();
            } else {
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                moveDirection = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            }
        } else {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            moveDirection = new Vec3(Math.cos(angle), 0, Math.sin(angle));
        }
    }

    private void doFakeAttack(boolean sweep) {
        this.swing(InteractionHand.MAIN_HAND);
        Level level = this.level();
        if (level instanceof ServerLevel sl) {
            float pitch = 0.9f + this.random.nextFloat() * 0.4f;
            sl.playSound(null, this.getX(), this.getY(), this.getZ(),
                    sweep ? SoundEvents.PLAYER_ATTACK_SWEEP : SoundEvents.PLAYER_ATTACK_KNOCKBACK,
                    SoundSource.PLAYERS, 0.7f, pitch);

            if (sweep && this.random.nextFloat() < 0.45f) {
                Vec3 look = this.getLookAngle();
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK,
                        this.getX() + look.x * 1.2, this.getY() + 1.0, this.getZ() + look.z * 1.2,
                        1, 0, 0, 0, 0);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level().isClientSide) {
            return;
        }

        remainingLifetime--;
        if (remainingLifetime <= 0) {
            vanishWithSmoke();
            return;
        }

        actionTimer++;
        stateDuration--;
        if (stateDuration <= 0) {
            pickNewRandomBehavior();
        }

        targetSearchCooldown--;
        if (targetSearchCooldown <= 0 || currentEnemyTarget == null || !currentEnemyTarget.isAlive()) {
            currentEnemyTarget = findTarget();
            targetSearchCooldown = 15;
        }

        byte behavior = getBehaviorType();

        // 1. Head & Body Rotation (Dynamic Player Aiming)
        if (currentEnemyTarget != null && currentEnemyTarget.isAlive()) {
            double dx = currentEnemyTarget.getX() - this.getX();
            double dy = currentEnemyTarget.getEyeY() - this.getEyeY();
            double dz = currentEnemyTarget.getZ() - this.getZ();
            float targetYaw = (float) (Math.atan2(-dx, dz) * (180.0 / Math.PI));
            float targetPitch = (float) (-(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * (180.0 / Math.PI)));

            // Add human micro-twitches
            if (behavior == BEHAVIOR_CROUCH_BAIT) {
                targetYaw += (this.random.nextFloat() - 0.5f) * 40.0f;
                targetPitch += (this.random.nextFloat() - 0.5f) * 25.0f;
            } else if (behavior == BEHAVIOR_RETREAT_HOP) {
                targetYaw += (this.random.nextFloat() - 0.5f) * 15.0f;
            }

            this.setYRot(targetYaw);
            this.setYHeadRot(targetYaw);
            this.setYBodyRot(targetYaw);
            this.setXRot(targetPitch);
        } else if (moveDirection.lengthSqr() > 0.001) {
            float dirYaw = (float) (Math.atan2(-moveDirection.x, moveDirection.z) * (180.0 / Math.PI));
            this.setYRot(dirYaw);
            this.setYHeadRot(dirYaw);
            this.setYBodyRot(dirYaw);
        }

        // 2. Obstacle / Wall Collision Handling
        if (this.horizontalCollision) {
            if (this.onGround()) {
                this.jumpFromGround();
            }
            moveDirection = new Vec3(-moveDirection.z, 0, moveDirection.x);
        }

        // 3. Movement speed & impulses per state
        double speed = 0.38;
        if (behavior == BEHAVIOR_CROUCH_BAIT) {
            // Rapid shift-spam (crouch baiting)
            this.setShiftKeyDown(actionTimer % 6 < 3);
            this.setSprinting(false);
            speed = 0.14;
            if (actionTimer % 8 == 0 && this.random.nextBoolean()) {
                doFakeAttack(false);
            }
        } else if (behavior == BEHAVIOR_SPRINT_RUSH) {
            this.setShiftKeyDown(false);
            this.setSprinting(true);
            speed = 0.42;

            // Crit Jump / Bunny Hop toward target
            if (this.onGround() && (this.random.nextFloat() < 0.45f || (currentEnemyTarget != null && this.distanceToSqr(currentEnemyTarget) < 16.0))) {
                this.jumpFromGround();
                Vec3 cur = this.getDeltaMovement();
                this.setDeltaMovement(cur.x * 1.22, 0.42, cur.z * 1.22);
            }

            if (currentEnemyTarget != null && this.distanceToSqr(currentEnemyTarget) <= 12.0) {
                if (actionTimer % 9 == 0) doFakeAttack(true);
            } else if (actionTimer % 18 == 0) {
                doFakeAttack(true);
            }
        } else if (behavior == BEHAVIOR_STRAFE_DODGE) {
            this.setShiftKeyDown(false);
            this.setSprinting(true);
            speed = 0.38;

            if (this.onGround() && this.random.nextFloat() < 0.35f) {
                this.jumpFromGround();
                Vec3 cur = this.getDeltaMovement();
                this.setDeltaMovement(cur.x * 1.15, 0.40, cur.z * 1.15);
            }

            if (actionTimer % 12 == 0) doFakeAttack(true);
        } else if (behavior == BEHAVIOR_RETREAT_HOP) {
            this.setShiftKeyDown(false);
            this.setSprinting(true);
            speed = 0.36;

            if (this.onGround() && this.random.nextFloat() < 0.6f) {
                this.jumpFromGround();
                Vec3 cur = this.getDeltaMovement();
                this.setDeltaMovement(cur.x * 1.2, 0.42, cur.z * 1.2);
            }

            if (actionTimer % 14 == 0) doFakeAttack(false);
        } else if (behavior == BEHAVIOR_ERRATIC_ZIGZAG) {
            this.setShiftKeyDown(false);
            this.setSprinting(true);
            speed = 0.44;

            if (actionTimer % 6 == 0) {
                double ang = (this.random.nextBoolean() ? 1.0 : -1.0) * (0.8 + this.random.nextFloat() * 0.4);
                moveDirection = new Vec3(
                        moveDirection.x * Math.cos(ang) - moveDirection.z * Math.sin(ang),
                        0,
                        moveDirection.x * Math.sin(ang) + moveDirection.z * Math.cos(ang)
                ).normalize();
            }

            if (this.onGround() && this.random.nextFloat() < 0.5f) {
                this.jumpFromGround();
            }

            if (actionTimer % 15 == 0) doFakeAttack(true);
        }

        // Apply movement velocity
        if (moveDirection.lengthSqr() > 0.001) {
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(moveDirection.x * speed, vel.y, moveDirection.z * speed);
        }

        // Random offhand interaction
        if (this.random.nextFloat() < 0.04f) {
            this.swing(InteractionHand.OFF_HAND);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide) {
            return false;
        }

        // Immune to attacks from its owner or allies
        UUID ownerId = getOwnerUUID();
        LivingEntity ownerEntity = getOwner();
        Entity attacker = source.getEntity();
        if (attacker != null) {
            if (ownerId != null && attacker.getUUID().equals(ownerId)) {
                return false;
            }
            if (ownerEntity != null && (attacker == ownerEntity || attacker.isAlliedTo(ownerEntity))) {
                return false;
            }
        }

        // Trap detonation upon being struck!
        triggerBlindnessTrap();
        return true;
    }

    private void triggerBlindnessTrap() {
        Level level = this.level();
        if (level instanceof ServerLevel serverLevel) {
            // Explosion sound & splash particles
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    this.getX(), this.getY() + 1.0, this.getZ(), 35, 0.6, 0.8, 0.6, 0.1);
            serverLevel.sendParticles(ParticleTypes.SQUID_INK,
                    this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.5, 0.5, 0.5, 0.08);
            serverLevel.sendParticles(ParticleTypes.POOF,
                    this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.4, 0.4, 0.4, 0.15);

            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.SPLASH_POTION_BREAK, SoundSource.PLAYERS, 1.2f, 0.9f);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1.0f, 1.4f);

            // Blindness & Slowness trap on all nearby enemies (excluding owner and allies)
            double radius = MushokuConfig.NORTH_GOD_CLONE_BLINDNESS_RADIUS.get();
            int blindnessTicks = MushokuConfig.NORTH_GOD_CLONE_BLINDNESS_DURATION.get();
            AABB trapBox = this.getBoundingBox().inflate(radius, 2.5, radius);
            UUID ownerId = getOwnerUUID();
            LivingEntity ownerEntity = getOwner();

            List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, trapBox,
                    e -> e.isAlive()
                            && !(e instanceof NorthGodCloneEntity)
                            && (ownerEntity == null || (e != ownerEntity && !e.isAlliedTo(ownerEntity)))
                            && (ownerId == null || !e.getUUID().equals(ownerId)));

            for (LivingEntity victim : victims) {
                victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, blindnessTicks, 0));
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
        }
        this.discard();
    }

    private void vanishWithSmoke() {
        Level level = this.level();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    this.getX(), this.getY() + 1.0, this.getZ(), 15, 0.4, 0.6, 0.4, 0.05);
            serverLevel.sendParticles(ParticleTypes.POOF,
                    this.getX(), this.getY() + 0.8, this.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.PHANTOM_BITE, SoundSource.PLAYERS, 0.8f, 1.8f);
        }
        this.discard();
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.remainingLifetime = tag.getInt("RemainingLifetime");
        if (tag.hasUUID("OwnerUUID")) {
            this.ownerUUID = tag.getUUID("OwnerUUID");
            this.entityData.set(DATA_OWNER_UUID, Optional.of(this.ownerUUID));
        }
        this.entityData.set(DATA_OWNER_NAME, tag.getString("OwnerName"));
        this.entityData.set(DATA_IS_SLIM, tag.getBoolean("IsSlim"));
        this.entityData.set(DATA_BEHAVIOR_TYPE, tag.getByte("BehaviorType"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RemainingLifetime", this.remainingLifetime);
        UUID oid = getOwnerUUID();
        if (oid != null) {
            tag.putUUID("OwnerUUID", oid);
        }
        tag.putString("OwnerName", getOwnerName());
        tag.putBoolean("IsSlim", isSlim());
        tag.putByte("BehaviorType", getBehaviorType());
    }
}
