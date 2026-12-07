package com.mushokucraft.entity.monster;

import com.mushokucraft.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class SabertoothWolfEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.sabertooth_wolf.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.sabertooth_wolf.walk");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("animation.sabertooth_wolf.attack");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("animation.sabertooth_wolf.death");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SabertoothWolfEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    public static boolean checkSabertoothSpawnRules(
            EntityType<SabertoothWolfEntity> type,
            ServerLevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random
    ) {
        return Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(3, new FollowPackLeaderGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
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

        controllers.add(new AnimationController<>(this, "attack", 0, event -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte) 4);
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 4) { // Attack animation event
            this.triggerAnim("attack", "attack");
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime == 36) { // Death animation is 1.8s (36 ticks)
            if (!this.level().isClientSide()) {
                DeadSabertoothWolfEntity deadWolf = new DeadSabertoothWolfEntity(ModEntities.DEAD_SABERTOOTH_WOLF.get(), this.level());
                deadWolf.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                deadWolf.setYBodyRot(this.yBodyRot);
                deadWolf.setYHeadRot(this.yHeadRot);
                this.level().addFreshEntity(deadWolf);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void setTarget(@org.jetbrains.annotations.Nullable net.minecraft.world.entity.LivingEntity target) {
        net.minecraft.world.entity.LivingEntity prevTarget = this.getTarget();
        super.setTarget(target);
        if (target != null && prevTarget != target && !this.level().isClientSide()) {
            java.util.List<SabertoothWolfEntity> nearbyWolves = this.level().getEntitiesOfClass(
                SabertoothWolfEntity.class, this.getBoundingBox().inflate(16.0D));
            for (SabertoothWolfEntity wolf : nearbyWolves) {
                if (wolf != this && wolf.getTarget() != target) {
                    wolf.setTarget(target);
                }
            }
        }
    }

    class FollowPackLeaderGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private final SabertoothWolfEntity wolf;
        private SabertoothWolfEntity leader;
        private int timeToRecalcPath;

        public FollowPackLeaderGoal(SabertoothWolfEntity wolf) {
            this.wolf = wolf;
        }

        @Override
        public boolean canUse() {
            if (this.wolf.getTarget() != null) return false;
            java.util.List<SabertoothWolfEntity> list = this.wolf.level().getEntitiesOfClass(SabertoothWolfEntity.class, this.wolf.getBoundingBox().inflate(8.0D, 4.0D, 8.0D));
            SabertoothWolfEntity foundLeader = null;
            for (SabertoothWolfEntity w : list) {
                if (w != this.wolf && w.getTarget() == null) {
                    foundLeader = w;
                    break;
                }
            }
            if (foundLeader == null) return false;
            if (this.wolf.distanceToSqr(foundLeader) < 25.0D) return false; // Don't start if already within 5 blocks
            this.leader = foundLeader;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            // Stop following if we get closer than 3 blocks (9.0D sqr)
            return this.leader != null && this.leader.isAlive() && this.wolf.distanceToSqr(this.leader) > 9.0D && this.wolf.getTarget() == null;
        }

        @Override
        public void start() {
            this.timeToRecalcPath = 0;
        }

        @Override
        public void stop() {
            this.leader = null;
            this.wolf.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = this.adjustedTickDelay(10);
                this.wolf.getNavigation().moveTo(this.leader, 1.0D);
            }
        }
    }
}





