package com.mushokucraft.entity.monster;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;

public class ArcaneToadEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ArcaneToadEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 28.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    public static boolean checkArcaneToadSpawnRules(
            EntityType<ArcaneToadEntity> type,
            ServerLevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random
    ) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (spawnType == MobSpawnType.SPAWNER || spawnType == MobSpawnType.SPAWN_EGG || spawnType == MobSpawnType.COMMAND) {
            return true;
        }
        BlockState below = level.getBlockState(pos.below());
        boolean validFloor = below.is(BlockTags.DIRT)
                || below.is(BlockTags.SAND)
                || below.is(Blocks.MUD)
                || below.is(Blocks.CLAY)
                || below.is(Blocks.MOSS_BLOCK);
        return validFloor && Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new ToadTongueAttackGoal(this, 1.15D));
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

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

    public double getTongueReach(LivingEntity target) {
        return this.getBbWidth() * 0.5D + target.getBbWidth() * 0.5D + MushokuConfig.ARCANE_TOAD_TONGUE_RANGE.get();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity livingTarget && !this.level().isClientSide()) {
            if (this.random.nextFloat() < MushokuConfig.ARCANE_TOAD_POISON_CHANCE.get().floatValue()) {
                livingTarget.addEffect(new MobEffectInstance(
                        MobEffects.POISON,
                        MushokuConfig.ARCANE_TOAD_POISON_DURATION.get(),
                        0
                ));
            }
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 4) {
            this.triggerAnim("attack", "attack");
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime == 24) { // Death animation is 1.2s (24 ticks)
            if (!this.level().isClientSide()) {
                DeadArcaneToadEntity deadToad = new DeadArcaneToadEntity(ModEntities.DEAD_ARCANE_TOAD.get(), this.level());
                deadToad.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                deadToad.setYBodyRot(this.yBodyRot);
                deadToad.setYHeadRot(this.yHeadRot);
                this.level().addFreshEntity(deadToad);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.FROG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.FROG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FROG_DEATH;
    }

    static class ToadTongueAttackGoal extends Goal {
        private final ArcaneToadEntity toad;
        private final double speedModifier;
        private int ticksUntilNextPath;
        private int attackAnimTick;
        private int cooldownTicks;
        private boolean isAttacking;

        public ToadTongueAttackGoal(ArcaneToadEntity toad, double speedModifier) {
            this.toad = toad;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.toad.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.toad.getTarget();
            return target != null && target.isAlive() && this.toad.isWithinRestriction(target.blockPosition());
        }

        @Override
        public void start() {
            this.ticksUntilNextPath = 0;
            this.attackAnimTick = 0;
            this.isAttacking = false;
        }

        @Override
        public void stop() {
            this.isAttacking = false;
            this.attackAnimTick = 0;
            this.toad.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = this.toad.getTarget();
            if (target == null) {
                return;
            }

            this.toad.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.cooldownTicks > 0) {
                this.cooldownTicks--;
            }

            double distance = this.toad.distanceTo(target);
            double reach = this.toad.getTongueReach(target);
            boolean canSee = this.toad.getSensing().hasLineOfSight(target);

            if (this.isAttacking) {
                this.toad.getNavigation().stop();
                this.attackAnimTick++;

                // Tongue reaches full extension around tick 7 of the 22-tick attack animation
                if (this.attackAnimTick == 7) {
                    if (distance <= reach + 0.6D && canSee) {
                        this.toad.doHurtTarget(target);
                    }
                }

                if (this.attackAnimTick >= 22) {
                    this.isAttacking = false;
                    this.attackAnimTick = 0;
                }
                return;
            }

            if (distance <= reach && canSee && this.cooldownTicks <= 0) {
                this.isAttacking = true;
                this.attackAnimTick = 0;
                this.cooldownTicks = 28;
                this.toad.getNavigation().stop();
                this.toad.level().broadcastEntityEvent(this.toad, (byte) 4);
                this.toad.level().playSound(null, this.toad.blockPosition(), SoundEvents.FROG_TONGUE, SoundSource.HOSTILE, 1.0F, 0.85F);
            } else {
                if (--this.ticksUntilNextPath <= 0) {
                    this.ticksUntilNextPath = 5;
                    this.toad.getNavigation().moveTo(target, this.speedModifier);
                }
            }
        }
    }
}
