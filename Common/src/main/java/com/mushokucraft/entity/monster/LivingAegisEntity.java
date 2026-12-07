package com.mushokucraft.entity.monster;

import com.mushokucraft.init.ModEffects;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.entity.DisturbMagicEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Barrier Dungeon Beast #1: Living Aegis.
 * Heavily armored Kekkai sentinel whose directional frontal barrier absorbs 80% of incoming frontal blows
 * and recoils attackers. Flanking from behind or shattering it with Disturb Magic breaks the ward.
 */
public class LivingAegisEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation SHIELD_UP_ANIM = RawAnimation.begin().thenLoop("shield_up");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");

    private static final byte EVENT_ATTACK = 4;

    private static final EntityDataAccessor<Boolean> DATA_SHIELD_ACTIVE =
            SynchedEntityData.defineId(LivingAegisEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int shieldBrokenTicks = 0;
    private int bashCooldown = 70;
    private int rearHitsAccumulated = 0;
    private boolean applyingRecoil = false;

    public LivingAegisEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 24;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SHIELD_ACTIVE, true);
    }

    public boolean isShieldActive() {
        return this.entityData.get(DATA_SHIELD_ACTIVE);
    }

    public void setShieldActive(boolean active) {
        this.entityData.set(DATA_SHIELD_ACTIVE, active);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05D, false));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.75D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel serverLevel) || !this.isAlive()) {
            return;
        }

        if (this.hasEffect(ModEffects.holder(ModEffects.MANA_BURNOUT)) && this.isShieldActive()) {
            shatterShield(serverLevel, 100);
        }

        if (this.shieldBrokenTicks > 0) {
            this.shieldBrokenTicks--;
            if (this.shieldBrokenTicks == 0) {
                this.setShieldActive(true);
                this.rearHitsAccumulated = 0;
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 0.8F, 1.35F);
                serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.2D, this.getZ(),
                        12, 0.45D, 0.55D, 0.45D, 0.06D);
            }
        }

        if (this.bashCooldown > 0) {
            this.bashCooldown--;
        }

        LivingEntity target = this.getTarget();
        this.setAggressive(target != null && target.isAlive());
        if (target != null && target.isAlive() && this.isShieldActive() && this.bashCooldown <= 0) {
            double distSqr = this.distanceToSqr(target);
            if (distSqr >= 9.0D && distSqr <= 49.0D && this.hasLineOfSight(target)) {
                // Shield bash lunge toward target
                Vec3 dir = target.position().subtract(this.position());
                dir = new Vec3(dir.x, 0.0D, dir.z);
                if (dir.lengthSqr() > 1.0E-4D) {
                    dir = dir.normalize();
                    this.setDeltaMovement(dir.x * 0.65D, Math.max(this.getDeltaMovement().y, 0.14D), dir.z * 0.65D);
                    this.hurtMarked = true;
                    this.bashCooldown = 95 + this.random.nextInt(30);
                    serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.55F, 1.4F);
                    serverLevel.broadcastEntityEvent(this, EVENT_ATTACK);
                }
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isDeadOrDying() || this.isInvulnerableTo(source)) {
            return super.hurt(source, amount);
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }

        boolean isDisturb = source.getDirectEntity() instanceof DisturbMagicEntity
                || source.getEntity() instanceof DisturbMagicEntity;
        if (isDisturb && this.level() instanceof ServerLevel sl) {
            boolean hit = super.hurt(source, amount + 6.0F);
            if (this.isShieldActive()) {
                shatterShield(sl, 110);
            }
            return hit;
        }

        if (this.isShieldActive() && this.level() instanceof ServerLevel serverLevel) {
            Vec3 sourcePos = source.getSourcePosition();
            if (sourcePos == null && source.getEntity() != null) {
                sourcePos = source.getEntity().position();
            }

            if (sourcePos != null) {
                Vec3 facingRaw = this.getLookAngle();
                Vec3 facing = new Vec3(facingRaw.x, 0.0D, facingRaw.z);
                Vec3 toAttackerRaw = sourcePos.subtract(this.position());
                Vec3 toAttacker = new Vec3(toAttackerRaw.x, 0.0D, toAttackerRaw.z);
                if (facing.lengthSqr() > 1.0E-5D && toAttacker.lengthSqr() > 1.0E-5D) {
                    double dot = facing.normalize().dot(toAttacker.normalize());
                    if (dot > 0.2D) {
                        // Blocked by frontal Kekkai phase shield
                        float blockedAmount = Math.max(0.5F, amount * 0.2F);
                        boolean hit = super.hurt(source, blockedAmount);
                        if (hit) {
                            serverLevel.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 0.9F);
                            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                    this.getX() + facing.normalize().x * 0.8D,
                                    this.getY() + 1.25D,
                                    this.getZ() + facing.normalize().z * 0.8D,
                                    12, 0.25D, 0.35D, 0.25D, 0.08D);

                            // Close-range melee recoil pulse (re-entrancy & Thorns guarded)
                            Entity attacker = source.getEntity();
                            if (!this.applyingRecoil && !source.is(DamageTypes.THORNS)
                                    && attacker instanceof LivingEntity le && le != this
                                    && this.distanceToSqr(le) <= 16.0D && !source.is(DamageTypeTags.IS_PROJECTILE)) {
                                Vec3 push = le.position().subtract(this.position());
                                if (push.lengthSqr() > 1.0E-4D) {
                                    push = push.normalize();
                                    le.push(push.x * 0.55D, 0.2D, push.z * 0.55D);
                                    le.hurtMarked = true;
                                }
                                this.applyingRecoil = true;
                                try {
                                    le.hurt(this.damageSources().indirectMagic(this, this), 2.0F);
                                } finally {
                                    this.applyingRecoil = false;
                                }
                            }
                        }
                        return hit;
                    } else if (dot < -0.25D && amount >= 4.0F) {
                        boolean hit = super.hurt(source, amount);
                        if (hit) {
                            // Flanking strikes crack the rear ward projector after 2 strong back hits
                            this.rearHitsAccumulated++;
                            if (this.rearHitsAccumulated >= 2) {
                                shatterShield(serverLevel, 80);
                            }
                        }
                        return hit;
                    }
                }
            }
        }

        return super.hurt(source, amount);
    }

    public void shatterShield(ServerLevel serverLevel, int brokenTicks) {
        if (!this.isShieldActive()) {
            this.shieldBrokenTicks = Math.max(this.shieldBrokenTicks, brokenTicks);
            return;
        }
        this.setShieldActive(false);
        this.shieldBrokenTicks = brokenTicks;
        this.rearHitsAccumulated = 0;
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.1F, 0.85F);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.9F, 1.3F);
        serverLevel.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 1.25D, this.getZ(),
                22, 0.5D, 0.6D, 0.5D, 0.14D);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EVENT_ATTACK);
            if (this.isShieldActive() && target instanceof LivingEntity living) {
                Vec3 knock = living.position().subtract(this.position());
                if (knock.lengthSqr() > 1.0E-4D) {
                    knock = knock.normalize();
                    living.push(knock.x * 0.75D, 0.26D, knock.z * 0.75D);
                    living.hurtMarked = true;
                }
            }
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ATTACK) {
            this.triggerAnim("action", "attack");
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= 28 && !this.isRemoved()) {
            if (!this.level().isClientSide()) {
                DeadLivingAegisEntity dead = new DeadLivingAegisEntity(ModEntities.DEAD_LIVING_AEGIS.get(), this.level());
                dead.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                dead.setYBodyRot(this.yBodyRot);
                dead.setYHeadRot(this.yHeadRot);
                this.level().addFreshEntity(dead);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("ShieldActive", this.isShieldActive());
        tag.putInt("ShieldBrokenTicks", this.shieldBrokenTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ShieldActive")) {
            this.setShieldActive(tag.getBoolean("ShieldActive"));
        }
        if (tag.contains("ShieldBrokenTicks")) {
            this.shieldBrokenTicks = tag.getInt("ShieldBrokenTicks");
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, event -> {
            if (this.isDeadOrDying()) {
                return event.setAndContinue(DEATH_ANIM);
            }
            if (event.isMoving()) {
                return event.setAndContinue(WALK_ANIM);
            }
            if (this.isShieldActive() && this.isAggressive()) {
                return event.setAndContinue(SHIELD_UP_ANIM);
            }
            return event.setAndContinue(IDLE_ANIM);
        }));

        controllers.add(new AnimationController<>(this, "action", 0, event -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
