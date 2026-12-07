package com.mushokucraft.entity.monster;

import com.mushokucraft.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
 * Teleportation Dungeon Beast #2: Warp Sentinel.
 * Dimensional mage construct that projects telegraphed Spatial Rift hazards at range,
 * safely swaps positions with exposed targets, and blinks away if cornered.
 */
public class WarpSentinelEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation CAST_ANIM = RawAnimation.begin().thenPlay("cast");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_CAST = 5;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int riftCooldown = 35;
    private int swapCooldown = 140;
    private int evadeCooldown = 80;
    private int castWindupTicks = 0;
    private int pendingCastMode = 0; // 1 = SpatialRift, 2 = WarpSwap

    public WarpSentinelEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 22;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 55.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.95D, false) {
            @Override
            public boolean canUse() {
                return !WarpSentinelEntity.this.shouldPauseMelee() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !WarpSentinelEntity.this.shouldPauseMelee() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10.0F));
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

        if (this.riftCooldown > 0) this.riftCooldown--;
        if (this.swapCooldown > 0) this.swapCooldown--;
        if (this.evadeCooldown > 0) this.evadeCooldown--;

        LivingEntity target = this.getTarget();
        if (this.castWindupTicks > 0) {
            this.castWindupTicks--;
            this.getNavigation().stop();
            if (target != null) {
                this.getLookControl().setLookAt(target, 30.0F, 30.0F);
                if (this.pendingCastMode == 2 && this.tickCount % 2 == 0) {
                    Vec3 a = this.position().add(0.0D, 1.2D, 0.0D);
                    Vec3 b = target.position().add(0.0D, 1.0D, 0.0D);
                    for (int i = 1; i <= 5; i++) {
                        Vec3 p = a.lerp(b, i / 6.0D);
                        serverLevel.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 1, 0.08D, 0.08D, 0.08D, 0.01D);
                    }
                }
            }
            if (this.castWindupTicks == 0) {
                executePendingCast(serverLevel, target);
            }
            return;
        }

        if (target == null || !target.isAlive()) {
            return;
        }

        double distSqr = this.distanceToSqr(target);

        // Maintain tactical distance from aggressive melee players via a short defensive blink
        if (distSqr < 10.0D && this.evadeCooldown <= 0) {
            Vec3 escape = DungeonMobUtils.findSafeArenaPoint(serverLevel, this, this.getX(), this.getY(), this.getZ(), 4.0D, 7.5D, 10);
            if (escape != null && escape.distanceToSqr(target.position()) > distSqr + 6.0D) {
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(),
                        16, 0.35D, 0.6D, 0.35D, 0.1D);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.8F, 1.25F);
                this.teleportTo(escape.x, escape.y, escape.z);
                this.evadeCooldown = 100 + this.random.nextInt(30);
                return;
            }
        }

        // Hold mid-range instead of mindlessly face-hugging while rifts are ready
        if (distSqr >= 36.0D && distSqr <= 169.0D && this.riftCooldown > 0) {
            this.getNavigation().stop();
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }

        boolean los = this.hasLineOfSight(target);
        if (this.swapCooldown <= 0 && distSqr >= 30.0D && distSqr <= 225.0D && los
                && DungeonMobUtils.hasClearLineBetween(serverLevel, this, target)) {
            this.pendingCastMode = 2;
            this.castWindupTicks = 18;
            this.swapCooldown = 190 + this.random.nextInt(40);
            serverLevel.broadcastEntityEvent(this, EVENT_CAST);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 0.85F, 1.4F);
        } else if (this.riftCooldown <= 0 && distSqr <= 324.0D && los) {
            this.pendingCastMode = 1;
            this.castWindupTicks = 12;
            this.riftCooldown = 75 + this.random.nextInt(25);
            serverLevel.broadcastEntityEvent(this, EVENT_CAST);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.HOSTILE, 0.9F, 1.2F);
        }
    }

    private void executePendingCast(ServerLevel serverLevel, LivingEntity target) {
        int mode = this.pendingCastMode;
        this.pendingCastMode = 0;
        if (target == null || !target.isAlive()) {
            return;
        }
        if (mode == 1) {
            SpatialRiftEntity rift = new SpatialRiftEntity(ModEntities.SPATIAL_RIFT.get(), serverLevel);
            double groundY = DungeonMobUtils.snapToGround(serverLevel, target.getX(), target.getY(), target.getZ(), 4);
            rift.moveTo(target.getX(), groundY + 0.02D, target.getZ(), 0.0F, 0.0F);
            rift.configure(this, 2.0F, 9.5F, 26, 22);
            serverLevel.addFreshEntity(rift);
        } else if (mode == 2) {
            Vec3 selfPos = this.position();
            Vec3 targetPos = target.position();
            boolean selfCanTakeTargetPos = DungeonMobUtils.canStandAt(serverLevel, this, targetPos.x, targetPos.y, targetPos.z, true);
            boolean targetCanTakeSelfPos = DungeonMobUtils.canStandAt(serverLevel, target, selfPos.x, selfPos.y, selfPos.z, true);

            if (selfCanTakeTargetPos && targetCanTakeSelfPos) {
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, selfPos.x, selfPos.y + 1.0D, selfPos.z, 22, 0.4D, 0.7D, 0.4D, 0.15D);
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, targetPos.x, targetPos.y + 1.0D, targetPos.z, 22, 0.4D, 0.7D, 0.4D, 0.15D);
                if (target.isPassenger()) {
                    target.stopRiding();
                }
                this.resetFallDistance();
                target.resetFallDistance();
                this.teleportTo(targetPos.x, targetPos.y, targetPos.z);
                target.teleportTo(selfPos.x, selfPos.y, selfPos.z);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 1));
                serverLevel.playSound(null, target.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.9F);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.2F);
            } else {
                // Safe fallback: telekinetic pull along clear line of sight
                Vec3 pull = selfPos.subtract(targetPos).normalize().scale(0.55D);
                target.push(pull.x, 0.25D, pull.z);
                target.hurtMarked = true;
                target.hurt(this.damageSources().indirectMagic(this, this), 5.0F);
            }
        }
    }

    private boolean shouldPauseMelee() {
        if (this.castWindupTicks > 0) {
            return true;
        }
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.hasLineOfSight(target)) {
            double distSqr = this.distanceToSqr(target);
            return distSqr >= 36.0D && distSqr <= 169.0D && this.riftCooldown > 0;
        }
        return false;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EVENT_ATTACK);
            if (target instanceof LivingEntity living) {
                Vec3 push = living.position().subtract(this.position());
                if (push.lengthSqr() > 1.0E-4D) {
                    push = push.normalize();
                    living.push(push.x * 0.45D, 0.18D, push.z * 0.45D);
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
        } else if (id == EVENT_CAST) {
            this.triggerAnim("action", "cast");
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= 24 && !this.isRemoved()) {
            if (!this.level().isClientSide()) {
                DeadWarpSentinelEntity dead = new DeadWarpSentinelEntity(ModEntities.DEAD_WARP_SENTINEL.get(), this.level());
                dead.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                dead.setYBodyRot(this.yBodyRot);
                dead.setYHeadRot(this.yHeadRot);
                this.level().addFreshEntity(dead);
                this.remove(RemovalReason.KILLED);
            }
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
            return event.setAndContinue(IDLE_ANIM);
        }));

        controllers.add(new AnimationController<>(this, "action", 0, event -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK_ANIM)
                .triggerableAnim("cast", CAST_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
