package com.mushokucraft.entity.monster;

import com.mushokucraft.init.ModDamageTypes;
import com.mushokucraft.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.entity.projectile.Projectile;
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
 * Teleportation Dungeon Beast #1: Rift Stalker.
 * Agile spatial predator that telegraphs a short blink-ambush behind its target
 * (constrained safely to cleared room space) and executes high-speed claw slashes.
 */
public class RiftStalkerEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation RUN_ANIM = RawAnimation.begin().thenLoop("run");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation CAST_ANIM = RawAnimation.begin().thenPlay("cast");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_CAST_BLINK = 5;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int blinkCooldown = 40;
    private int blinkWindupTicks = 0;
    private int sprintSurgeTicks = 0;
    private int pendingComboSlashTicks = 0;

    public RiftStalkerEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 18;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 48.0D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, false) {
            @Override
            public boolean canUse() {
                return RiftStalkerEntity.this.blinkWindupTicks <= 0 && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return RiftStalkerEntity.this.blinkWindupTicks <= 0 && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.85D));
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

        if (this.sprintSurgeTicks > 0) {
            this.sprintSurgeTicks--;
            this.setSprinting(true);
            if (this.sprintSurgeTicks == 0) {
                this.setSprinting(false);
            }
        }

        if (this.blinkWindupTicks > 0) {
            this.blinkWindupTicks--;
            this.getNavigation().stop();
            if (this.tickCount % 2 == 0) {
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                        this.getX(), this.getY() + 0.7D, this.getZ(),
                        5, 0.35D, 0.4D, 0.35D, 0.08D);
            }
            if (this.blinkWindupTicks == 0) {
                performSafeBlink(serverLevel);
            }
            return;
        }

        if (this.pendingComboSlashTicks > 0 && this.blinkWindupTicks == 0) {
            this.pendingComboSlashTicks--;
            if (this.pendingComboSlashTicks == 0) {
                performFollowupClawSlash(serverLevel);
            }
        }

        if (this.blinkCooldown > 0) {
            this.blinkCooldown--;
        }

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.blinkCooldown <= 0) {
            double distSqr = this.distanceToSqr(target);
            if (distSqr >= 12.25D && distSqr <= 324.0D && this.hasLineOfSight(target)) {
                this.blinkWindupTicks = 8;
                this.blinkCooldown = 90 + this.random.nextInt(30);
                serverLevel.broadcastEntityEvent(this, EVENT_CAST_BLINK);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 0.9F, 1.35F);
            }
        }
    }

    private void performSafeBlink(ServerLevel serverLevel) {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        Vec3 dest = DungeonMobUtils.findSafeBehindOrNear(this, target, 2.2D);
        if (dest == null) {
            return;
        }

        serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.65D, this.getZ(),
                18, 0.35D, 0.45D, 0.35D, 0.14D);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.9F, 1.15F);

        this.teleportTo(dest.x, dest.y, dest.z);
        this.lookAt(target, 180.0F, 45.0F);
        this.sprintSurgeTicks = 45;
        this.setSprinting(true);

        serverLevel.sendParticles(ParticleTypes.PORTAL, dest.x, dest.y + 0.65D, dest.z,
                20, 0.35D, 0.45D, 0.35D, 0.15D);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.95F, 1.3F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && !this.level().isClientSide() && this.blinkWindupTicks == 0) {
            boolean rangedOrMagic = source.is(DamageTypeTags.IS_PROJECTILE)
                    || source.is(ModDamageTypes.MAGIC)
                    || source.getDirectEntity() instanceof Projectile
                    || (source.getEntity() != null && this.distanceToSqr(source.getEntity()) > 36.0D);
            if (rangedOrMagic) {
                // Pressure archers/mages by cutting blink cooldown on ranged or spell hits
                this.blinkCooldown = Math.min(this.blinkCooldown, 12);
            }
        }
        return damaged;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EVENT_ATTACK);
            if (target instanceof LivingEntity living) {
                if (this.pendingComboSlashTicks <= 0 && (this.sprintSurgeTicks > 0 || this.random.nextFloat() < 0.65F)) {
                    this.pendingComboSlashTicks = 7;
                }
                Vec3 myLookRaw = this.getLookAngle();
                Vec3 myLook = new Vec3(myLookRaw.x, 0.0D, myLookRaw.z).normalize();
                Vec3 targetLookRaw = living.getLookAngle();
                Vec3 targetLook = new Vec3(targetLookRaw.x, 0.0D, targetLookRaw.z).normalize();
                if (myLook.dot(targetLook) > 0.35D) {
                    // Backstab ambush bonus (bypass main-hit i-frames while preserving post-hit immunity)
                    int prevInvuln = living.invulnerableTime;
                    living.invulnerableTime = 0;
                    living.hurt(this.damageSources().magic(), 3.0F);
                    living.invulnerableTime = Math.max(prevInvuln, living.invulnerableTime);
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.CRIT, living.getX(), living.getY() + living.getBbHeight() * 0.5D,
                                living.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.12D);
                    }
                }
            }
        }
        return hurt;
    }

    private void performFollowupClawSlash(ServerLevel serverLevel) {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.distanceToSqr(target) > 9.0D) {
            return;
        }
        this.lookAt(target, 180.0F, 45.0F);
        int prevInvuln = target.invulnerableTime;
        target.invulnerableTime = 0;
        boolean hit = target.hurt(this.damageSources().mobAttack(this), 5.0F);
        target.invulnerableTime = Math.max(prevInvuln, target.invulnerableTime);
        if (hit) {
            serverLevel.broadcastEntityEvent(this, EVENT_ATTACK);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.85F, 1.35F);
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() * 0.55D,
                    target.getZ(), 2, 0.2D, 0.1D, 0.2D, 0.0D);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ATTACK) {
            this.triggerAnim("action", "attack");
            return;
        } else if (id == EVENT_CAST_BLINK) {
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
                DeadRiftStalkerEntity dead = new DeadRiftStalkerEntity(ModEntities.DEAD_RIFT_STALKER.get(), this.level());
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
        controllers.add(new AnimationController<>(this, "main", 4, event -> {
            if (this.isDeadOrDying()) {
                return event.setAndContinue(DEATH_ANIM);
            }
            if (event.isMoving()) {
                if (this.isSprinting() || this.getDeltaMovement().horizontalDistanceSqr() > 0.025D) {
                    return event.setAndContinue(RUN_ANIM);
                }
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
