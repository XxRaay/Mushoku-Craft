package com.mushokucraft.entity.monster;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.List;

public class EntEntity extends Monster implements GeoEntity {
    public static final int STATE_DISGUISED = 0;
    public static final int STATE_EXITING_DISGUISE = 1;
    public static final int STATE_AWAKE = 2;
    public static final int STATE_ENTERING_DISGUISE = 3;

    private static final int EXIT_DISGUISE_TICKS = 16;  // 0.8s
    private static final int ENTER_DISGUISE_TICKS = 22; // 1.1s
    private static final int DEATH_ANIM_TICKS = 26;     // 1.3s

    private static final EntityDataAccessor<Integer> DATA_ENT_STATE =
            SynchedEntityData.defineId(EntEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation DISGUISE_ANIM = RawAnimation.begin().thenLoop("disguise");
    private static final RawAnimation ENTER_DISGUISE_ANIM = RawAnimation.begin().thenPlayAndHold("enter_disguise");
    private static final RawAnimation EXIT_DISGUISE_ANIM = RawAnimation.begin().thenPlayAndHold("exit_disguise");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int transitionTicks = 0;
    private int noPlayerSeenTicks = 0;
    @Nullable
    private LivingEntity pendingTarget = null;

    public EntEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 45.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    public static boolean checkEntSpawnRules(EntityType<EntEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (spawnType == MobSpawnType.SPAWNER) {
            return true;
        }
        BlockState below = level.getBlockState(pos.below());
        boolean validFloor = below.is(BlockTags.DIRT) || below.is(Blocks.MOSS_BLOCK);
        return validFloor && pos.getY() >= 55 && Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ENT_STATE, STATE_DISGUISED);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.setEntState(STATE_DISGUISED);
        this.transitionTicks = 0;
        this.noPlayerSeenTicks = 0;
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    public int getEntState() {
        return this.entityData.get(DATA_ENT_STATE);
    }

    public void setEntState(int state) {
        this.entityData.set(DATA_ENT_STATE, state);
    }

    public boolean isAwake() {
        return getEntState() == STATE_AWAKE;
    }

    public boolean isDisguised() {
        return getEntState() == STATE_DISGUISED;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EntMeleeAttackGoal(this, 1.15D));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.85D) {
            @Override
            public boolean canUse() {
                return EntEntity.this.isAwake() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return EntEntity.this.isAwake() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F) {
            @Override
            public boolean canUse() {
                return EntEntity.this.isAwake() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return EntEntity.this.isAwake() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                return EntEntity.this.isAwake() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return EntEntity.this.isAwake() && super.canContinueToUse();
            }
        });

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return EntEntity.this.isAwake() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return EntEntity.this.isAwake() && super.canContinueToUse();
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() || this.isDeadOrDying()) {
            return;
        }

        int state = getEntState();
        switch (state) {
            case STATE_DISGUISED -> tickDisguised();
            case STATE_EXITING_DISGUISE -> tickExitingDisguise();
            case STATE_AWAKE -> tickAwake();
            case STATE_ENTERING_DISGUISE -> tickEnteringDisguise();
        }
    }

    private void tickDisguised() {
        haltHorizontalMovement();
        if (this.getTarget() != null) {
            this.setTarget(null);
        }

        Player ambushTarget = findPlayerWithinAmbushRange();
        if (ambushTarget != null) {
            startExitingDisguise(ambushTarget);
        }
    }

    private void tickExitingDisguise() {
        haltHorizontalMovement();
        if (--this.transitionTicks <= 0) {
            setEntState(STATE_AWAKE);
            this.noPlayerSeenTicks = 0;
            if (this.pendingTarget != null && this.pendingTarget.isAlive() && isValidTarget(this.pendingTarget)) {
                this.setTarget(this.pendingTarget);
            }
            this.pendingTarget = null;
        }
    }

    private void tickAwake() {
        if (hasVisiblePlayer()) {
            this.noPlayerSeenTicks = 0;
        } else {
            this.noPlayerSeenTicks++;
            if (this.noPlayerSeenTicks >= MushokuConfig.ENT_DISGUISE_TIMEOUT_TICKS.get()) {
                startEnteringDisguise();
            }
        }
    }

    private void tickEnteringDisguise() {
        haltHorizontalMovement();
        if (this.getTarget() != null) {
            this.setTarget(null);
        }

        Player ambushTarget = findPlayerWithinAmbushRange();
        if (ambushTarget != null) {
            startExitingDisguise(ambushTarget);
            return;
        }

        if (--this.transitionTicks <= 0) {
            setEntState(STATE_DISGUISED);
            this.noPlayerSeenTicks = 0;
        }
    }

    private void haltHorizontalMovement() {
        this.getNavigation().stop();
        Vec3 vel = this.getDeltaMovement();
        if (vel.x != 0.0D || vel.z != 0.0D) {
            this.setDeltaMovement(0.0D, vel.y, 0.0D);
        }
    }

    @Nullable
    private Player findPlayerWithinAmbushRange() {
        double range = MushokuConfig.ENT_AMBUSH_RANGE.get();
        double rangeSq = range * range;
        List<Player> players = this.level().getEntitiesOfClass(
                Player.class,
                this.getBoundingBox().inflate(range + 1.0D),
                this::isValidPlayer
        );

        Player closest = null;
        double bestDistSq = rangeSq;
        for (Player player : players) {
            double distSq = this.distanceToSqr(player);
            if (distSq <= bestDistSq) {
                bestDistSq = distSq;
                closest = player;
            }
        }
        return closest;
    }

    private boolean hasVisiblePlayer() {
        LivingEntity currentTarget = this.getTarget();
        if (currentTarget instanceof Player targetPlayer && isValidPlayer(targetPlayer) && this.hasLineOfSight(targetPlayer)) {
            return true;
        }

        double followRange = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        List<Player> players = this.level().getEntitiesOfClass(
                Player.class,
                this.getBoundingBox().inflate(followRange),
                this::isValidPlayer
        );
        for (Player player : players) {
            if (this.distanceToSqr(player) <= followRange * followRange && this.hasLineOfSight(player)) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidPlayer(Player player) {
        return player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (entity instanceof Player player) {
            return isValidPlayer(player);
        }
        return entity.isAlive();
    }

    private void startExitingDisguise(@Nullable LivingEntity triggerEntity) {
        setEntState(STATE_EXITING_DISGUISE);
        this.transitionTicks = EXIT_DISGUISE_TICKS;
        this.pendingTarget = triggerEntity;
        this.noPlayerSeenTicks = 0;
        this.getNavigation().stop();

        if (triggerEntity != null) {
            this.getLookControl().setLookAt(triggerEntity, 30.0F, 30.0F);
        }

        this.level().playSound(null, this.blockPosition(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.HOSTILE, 1.2F, 0.75F);
        this.level().playSound(null, this.blockPosition(), SoundEvents.WOOD_BREAK, SoundSource.HOSTILE, 0.9F, 0.65F);
        spawnBarkAndLeafParticles(14);
    }

    private void startEnteringDisguise() {
        setEntState(STATE_ENTERING_DISGUISE);
        this.transitionTicks = ENTER_DISGUISE_TICKS;
        this.noPlayerSeenTicks = 0;
        this.pendingTarget = null;
        this.setTarget(null);
        this.getNavigation().stop();

        this.level().playSound(null, this.blockPosition(), SoundEvents.AZALEA_LEAVES_STEP, SoundSource.HOSTILE, 1.0F, 0.8F);
        spawnBarkAndLeafParticles(10);
    }

    private void spawnBarkAndLeafParticles(int count) {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.defaultBlockState()),
                    this.getX(), this.getY() + 1.5D, this.getZ(),
                    count, 0.55D, 0.9D, 0.55D, 0.08D
            );
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LOG.defaultBlockState()),
                    this.getX(), this.getY() + 1.0D, this.getZ(),
                    Math.max(4, count / 2), 0.35D, 0.6D, 0.35D, 0.05D
            );
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide() && this.isAlive()) {
            this.noPlayerSeenTicks = 0;
            LivingEntity attacker = source.getEntity() instanceof LivingEntity living && isValidTarget(living) ? living : null;
            int state = getEntState();
            if (state == STATE_DISGUISED || state == STATE_ENTERING_DISGUISE) {
                startExitingDisguise(attacker);
            } else if (attacker != null && this.getTarget() == null) {
                this.setTarget(attacker);
            }
        }
        return hurt;
    }

    @Override
    public boolean isPushable() {
        return getEntState() == STATE_AWAKE && super.isPushable();
    }

    @Override
    protected void doPush(Entity entity) {
        if (getEntState() == STATE_AWAKE) {
            super.doPush(entity);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity livingTarget && !this.level().isClientSide()) {
            livingTarget.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    MushokuConfig.ENT_ROOT_SLOW_DURATION.get(),
                    0
            ));
        }
        return hurt;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, event -> {
            if (this.isDeadOrDying()) {
                return event.setAndContinue(DEATH_ANIM);
            }
            int state = this.getEntState();
            if (state == STATE_DISGUISED) {
                return event.setAndContinue(DISGUISE_ANIM);
            }
            if (state == STATE_EXITING_DISGUISE) {
                return event.setAndContinue(EXIT_DISGUISE_ANIM);
            }
            if (state == STATE_ENTERING_DISGUISE) {
                return event.setAndContinue(ENTER_DISGUISE_ANIM);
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
    public void handleEntityEvent(byte id) {
        if (id == 4) {
            this.triggerAnim("attack", "attack");
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime == DEATH_ANIM_TICKS) {
            if (!this.level().isClientSide()) {
                DeadEntEntity deadEnt = new DeadEntEntity(ModEntities.DEAD_ENT.get(), this.level());
                deadEnt.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                deadEnt.setYBodyRot(this.yBodyRot);
                deadEnt.setYHeadRot(this.yHeadRot);
                this.level().addFreshEntity(deadEnt);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("EntState", getEntState());
        tag.putInt("TransitionTicks", this.transitionTicks);
        tag.putInt("NoPlayerSeenTicks", this.noPlayerSeenTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("EntState")) {
            setEntState(tag.getInt("EntState"));
        }
        this.transitionTicks = tag.getInt("TransitionTicks");
        this.noPlayerSeenTicks = tag.getInt("NoPlayerSeenTicks");
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return isAwake() ? SoundEvents.WOOD_STEP : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.WOOD_STEP, 0.45F, 0.75F);
    }

    static class EntMeleeAttackGoal extends Goal {
        private final EntEntity ent;
        private final double speedModifier;
        private int ticksUntilNextPath;
        private int attackAnimTick;
        private int cooldownTicks;
        private boolean isAttacking;

        public EntMeleeAttackGoal(EntEntity ent, double speedModifier) {
            this.ent = ent;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.ent.isAwake()) {
                return false;
            }
            LivingEntity target = this.ent.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            if (!this.ent.isAwake()) {
                return false;
            }
            LivingEntity target = this.ent.getTarget();
            return target != null && target.isAlive() && this.ent.isWithinRestriction(target.blockPosition());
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
            this.ent.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = this.ent.getTarget();
            if (target == null) {
                return;
            }

            this.ent.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.cooldownTicks > 0) {
                this.cooldownTicks--;
            }

            double distance = this.ent.distanceTo(target);
            double reach = this.ent.getBbWidth() * 0.5D + target.getBbWidth() * 0.5D + 1.6D;
            boolean canSee = this.ent.getSensing().hasLineOfSight(target);

            if (this.isAttacking) {
                this.ent.getNavigation().stop();
                this.attackAnimTick++;

                // Hit lands mid-swing during the 17-tick (0.85s) attack animation
                if (this.attackAnimTick == 8) {
                    if (distance <= reach + 0.7D && canSee) {
                        this.ent.doHurtTarget(target);
                        this.ent.level().playSound(null, this.ent.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 0.9F, 0.75F);
                    }
                }

                if (this.attackAnimTick >= 17) {
                    this.isAttacking = false;
                    this.attackAnimTick = 0;
                }
                return;
            }

            if (distance <= reach && canSee && this.cooldownTicks <= 0) {
                this.isAttacking = true;
                this.attackAnimTick = 0;
                this.cooldownTicks = 28;
                this.ent.getNavigation().stop();
                this.ent.level().broadcastEntityEvent(this.ent, (byte) 4);
                this.ent.level().playSound(null, this.ent.blockPosition(), SoundEvents.WOOD_HIT, SoundSource.HOSTILE, 1.0F, 0.7F);
            } else {
                if (--this.ticksUntilNextPath <= 0) {
                    this.ticksUntilNextPath = 5;
                    this.ent.getNavigation().moveTo(target, this.speedModifier);
                }
            }
        }
    }
}
