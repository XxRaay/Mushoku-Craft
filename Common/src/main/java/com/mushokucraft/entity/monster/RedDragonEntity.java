package com.mushokucraft.entity.monster;

import com.mushokucraft.config.MushokuConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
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

/**
 * Red Dragon Boss (Mushoku Tensei).
 * Predominantly airborne apex predator with ground combat capability,
 * hunger-driven hunting (excluding undead/arthropods), anti-cheese block
 * breaking, multi-phase attacks, and a boss bar.
 */
public class RedDragonEntity extends Monster implements GeoEntity {
    public static final byte STATE_GROUNDED = 0;
    public static final byte STATE_TAKING_OFF = 1;
    public static final byte STATE_FLYING = 2;
    public static final byte STATE_LANDING = 3;

    private static final EntityDataAccessor<Byte> DATA_FLIGHT_STATE =
            SynchedEntityData.defineId(RedDragonEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_BREATHING_FIRE =
            SynchedEntityData.defineId(RedDragonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_HUNGER =
            SynchedEntityData.defineId(RedDragonEntity.class, EntityDataSerializers.FLOAT);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("fly");
    private static final RawAnimation TAKEOFF_ANIM = RawAnimation.begin().thenPlay("takeoff");
    private static final RawAnimation LAND_ANIM = RawAnimation.begin().thenPlay("land");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation FIRE_BREATH_ANIM = RawAnimation.begin().thenPlay("fire_breath");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");
    private static final int DEATH_ANIM_TICKS = 44;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private final PathNavigation groundNavigation;
    private final PathNavigation flyingNavigation;

    private int flightTransitionTicks = 0;
    private int phaseTimerTicks = 0;
    private int meleeCooldown = 0;
    private int fireBreathCooldown = 60;
    private int fireballCooldown = 40;
    private int wingSlamCooldown = 100;
    private int diveCooldown = 120;
    private int fireBreathTicks = 0;
    private int diveTicks = 0;
    private int stuckTicks = 0;
    private int outOfCombatTicks = 0;
    private Vec3 lastPosCheck = Vec3.ZERO;

    public RedDragonEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 250;
        this.groundNavigation = new GroundPathNavigation(this, level);
        this.flyingNavigation = new FlyingPathNavigation(this, level);
        this.moveControl = new DragonMoveControl(this);
        this.setHunger(level.random.nextFloat() * 100.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MushokuConfig.RED_DRAGON_MAX_HEALTH.get())
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.FLYING_SPEED, 0.90D)
                .add(Attributes.ATTACK_DAMAGE, MushokuConfig.RED_DRAGON_ATTACK_DAMAGE.get())
                .add(Attributes.ARMOR, MushokuConfig.RED_DRAGON_ARMOR.get())
                .add(Attributes.ARMOR_TOUGHNESS, MushokuConfig.RED_DRAGON_ARMOR_TOUGHNESS.get())
                .add(Attributes.FOLLOW_RANGE, 80.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.STEP_HEIGHT, 2.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLIGHT_STATE, STATE_FLYING);
        builder.define(DATA_BREATHING_FIRE, false);
        builder.define(DATA_HUNGER, 50.0F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new DragonCombatGoal(this));
        this.goalSelector.addGoal(2, new DragonFlightPatrolGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.9D) {
            @Override
            public boolean canUse() {
                return RedDragonEntity.this.isGrounded() && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false, null));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                this,
                LivingEntity.class,
                15,
                false,
                false,
                entity -> this.shouldHuntPrey() && isEdiblePrey(entity)
        ));
    }

    public byte getFlightState() {
        return this.entityData.get(DATA_FLIGHT_STATE);
    }

    public void setFlightState(byte state) {
        this.entityData.set(DATA_FLIGHT_STATE, state);
        boolean airborne = state != STATE_GROUNDED;
        this.setNoGravity(airborne);
        this.navigation = airborne ? this.flyingNavigation : this.groundNavigation;
    }

    public boolean isGrounded() {
        return getFlightState() == STATE_GROUNDED;
    }

    public boolean isFlying() {
        return getFlightState() == STATE_FLYING;
    }

    public boolean isAirborneState() {
        return getFlightState() != STATE_GROUNDED;
    }

    public boolean isBreathingFire() {
        return this.entityData.get(DATA_BREATHING_FIRE);
    }

    public void setBreathingFire(boolean breathing) {
        this.entityData.set(DATA_BREATHING_FIRE, breathing);
    }

    public float getHunger() {
        return this.entityData.get(DATA_HUNGER);
    }

    public void setHunger(float hunger) {
        this.entityData.set(DATA_HUNGER, Mth.clamp(hunger, 0.0F, 100.0F));
    }

    public boolean isHungry() {
        return getHunger() <= MushokuConfig.RED_DRAGON_HUNGER_HUNT_THRESHOLD.get().floatValue();
    }

    public boolean shouldHuntPrey() {
        if (isHungry()) {
            return true;
        }
        return this.getHealth() < this.getMaxHealth() * 0.75F && !(this.getTarget() instanceof Player);
    }

    public boolean isEnraged() {
        return this.getHealth() <= this.getMaxHealth() * 0.5F;
    }

    public void beginTakeoff() {
        if (getFlightState() == STATE_GROUNDED || getFlightState() == STATE_LANDING) {
            setFlightState(STATE_TAKING_OFF);
            this.getNavigation().stop();
            this.flightTransitionTicks = 32; // Matches 1.6s takeoff animation
            this.phaseTimerTicks = 340 + this.random.nextInt(220);
            this.setDeltaMovement(this.getDeltaMovement().x, 0.45, this.getDeltaMovement().z);
            this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 2.0F, 0.75F);
        }
    }

    public void beginLanding() {
        if (getFlightState() == STATE_FLYING) {
            setFlightState(STATE_LANDING);
            this.getNavigation().stop();
            this.diveTicks = 0;
            this.flightTransitionTicks = 400; // Safety timeout only; lands on actual ground contact
            this.phaseTimerTicks = 180 + this.random.nextInt(140);
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnData
    ) {
        this.setHunger(level.getRandom().nextFloat() * 100.0F);
        if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
            // Natural dragons start airborne above terrain
            this.setFlightState(STATE_FLYING);
            this.phaseTimerTicks = 400 + level.getRandom().nextInt(200);
            this.setPos(this.getX(), this.getY() + 10.0D, this.getZ());
        } else {
            this.setFlightState(STATE_GROUNDED);
            this.phaseTimerTicks = 100;
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
    }

    public static boolean checkRedDragonSpawnRules(
            EntityType<RedDragonEntity> type,
            ServerLevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random
    ) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (spawnType == MobSpawnType.SPAWN_EGG || spawnType == MobSpawnType.COMMAND) {
            return true;
        }
        int rarityRoll = Math.max(1, MushokuConfig.RED_DRAGON_SPAWN_RARITY_ROLL.get());
        if (random.nextInt(rarityRoll) != 0) {
            return false;
        }
        if (pos.getY() < 64 || !level.canSeeSky(pos)) {
            return false;
        }
        double spacing = MushokuConfig.RED_DRAGON_MIN_SPACING.get();
        AABB checkBox = new AABB(pos).inflate(spacing);
        List<RedDragonEntity> nearby = level.getEntitiesOfClass(RedDragonEntity.class, checkBox);
        return nearby.isEmpty();
    }

    public static boolean isEdiblePrey(LivingEntity entity) {
        return entity != null && entity.isAlive() && isEdiblePreyType(entity);
    }

    public static boolean isEdiblePreyType(LivingEntity entity) {
        if (entity == null) return false;
        if (entity instanceof Player || entity instanceof RedDragonEntity) {
            return false;
        }
        if (entity instanceof ArmorStand || entity instanceof AbstractGolem) {
            return false;
        }
        if (entity.getType().is(EntityTypeTags.UNDEAD) || entity.getType().is(EntityTypeTags.ARTHROPOD)) {
            return false;
        }
        if (entity instanceof Slime || entity instanceof Creeper || entity instanceof Ghast || entity instanceof Blaze) {
            return false;
        }
        return entity instanceof Mob;
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim) {
        boolean result = super.killedEntity(level, victim);
        if (isEdiblePreyType(victim)) {
            float gain = MushokuConfig.RED_DRAGON_HUNGER_PER_KILL.get().floatValue()
                    + Math.min(25.0F, victim.getMaxHealth() * 0.5F);
            this.setHunger(this.getHunger() + gain);
            this.heal(15.0F);
            this.playSound(SoundEvents.GENERIC_EAT, 2.0F, 0.7F);
        }
        return result;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            tickClientEffects();
        }
    }

    private void tickClientEffects() {
        if (this.isBreathingFire()) {
            Vec3 mouthPos = getMouthPosition();
            Vec3 look = this.getLookAngle();
            for (int i = 0; i < 6; i++) {
                double spread = 0.25;
                Vec3 vel = look.scale(1.15 + this.random.nextDouble() * 0.45).add(
                        (this.random.nextDouble() - 0.5) * spread,
                        (this.random.nextDouble() - 0.5) * spread,
                        (this.random.nextDouble() - 0.5) * spread
                );
                this.level().addParticle(ParticleTypes.FLAME, mouthPos.x, mouthPos.y, mouthPos.z, vel.x, vel.y, vel.z);
                if (i % 2 == 0) {
                    this.level().addParticle(ParticleTypes.LARGE_SMOKE, mouthPos.x, mouthPos.y, mouthPos.z, vel.x * 0.5, vel.y * 0.5, vel.z * 0.5);
                }
            }
        } else if (this.isEnraged() && this.random.nextInt(3) == 0) {
            this.level().addParticle(
                    ParticleTypes.FLAME,
                    this.getRandomX(0.8),
                    this.getRandomY(),
                    this.getRandomZ(0.8),
                    0.0, 0.05, 0.0
            );
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        // Update Boss Bar
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.isEnraged()) {
            this.bossEvent.setColor(BossEvent.BossBarColor.YELLOW);
        } else {
            this.bossEvent.setColor(BossEvent.BossBarColor.RED);
        }

        // Cooldowns
        if (meleeCooldown > 0) meleeCooldown--;
        if (fireBreathCooldown > 0) fireBreathCooldown--;
        if (fireballCooldown > 0) fireballCooldown--;
        if (wingSlamCooldown > 0) wingSlamCooldown--;
        if (diveCooldown > 0) diveCooldown--;
        if (phaseTimerTicks > 0) phaseTimerTicks--;

        // Hunger decay
        float decay = MushokuConfig.RED_DRAGON_HUNGER_DECAY_PER_TICK.get().floatValue();
        if (isAirborneState()) decay *= 1.5F;
        if (isBreathingFire()) decay += 0.08F;
        setHunger(getHunger() - decay);

        // Out-of-combat hunger-to-heal regeneration
        LivingEntity currentTarget = this.getTarget();
        if ((currentTarget == null || !currentTarget.isAlive()) && this.getLastHurtByMob() == null) {
            outOfCombatTicks++;
            if (outOfCombatTicks >= 60 && this.tickCount % 20 == 0) {
                if (this.getHealth() < this.getMaxHealth() && this.getHunger() > 15.0F) {
                    this.heal(3.0F);
                    setHunger(getHunger() - 1.0F);
                }
            }
        } else {
            outOfCombatTicks = 0;
        }

        // Flight transition handling
        byte state = getFlightState();
        if (state == STATE_TAKING_OFF) {
            flightTransitionTicks--;
            this.setDeltaMovement(this.getDeltaMovement().x * 0.95, 0.36, this.getDeltaMovement().z * 0.95);
            if (flightTransitionTicks <= 0) {
                setFlightState(STATE_FLYING);
            }
        } else if (state == STATE_LANDING) {
            flightTransitionTicks--;
            int groundY = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.blockPosition().getX(), this.blockPosition().getZ());
            double heightAboveGround = this.getY() - groundY;
            double descendSpeed = heightAboveGround > 16.0D ? -0.85D : (heightAboveGround > 5.0D ? -0.58D : -0.35D);
            this.setDeltaMovement(this.getDeltaMovement().x * 0.9, descendSpeed, this.getDeltaMovement().z * 0.9);
            if (this.onGround() || this.verticalCollisionBelow || this.isInWater()) {
                setFlightState(STATE_GROUNDED);
                this.phaseTimerTicks = 180 + this.random.nextInt(140);
                this.setDeltaMovement(this.getDeltaMovement().x, 0.0, this.getDeltaMovement().z);
            } else if (flightTransitionTicks <= 0) {
                // Could not touch down cleanly; resume flying instead of dropping mid-air
                setFlightState(STATE_FLYING);
                this.phaseTimerTicks = 200;
            }
        }

        // Anti-cheese stuck check when chasing a target
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            if (this.tickCount % 10 == 0) {
                double movedSqr = this.position().distanceToSqr(this.lastPosCheck);
                this.lastPosCheck = this.position();
                if (movedSqr < 0.25D && this.distanceToSqr(target) > 36.0D && !isBreathingFire()) {
                    stuckTicks += 10;
                    if (stuckTicks >= 20) {
                        breakObstructingBlocks(1.2D);
                        if (isGrounded()) {
                            beginTakeoff();
                        }
                        stuckTicks = 0;
                    }
                } else {
                    stuckTicks = 0;
                }
            }
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isAirborneState()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.88D));
        } else {
            super.travel(travelVector);
        }
    }

    public Vec3 getMouthPosition() {
        Vec3 look = this.getLookAngle();
        return new Vec3(
                this.getX() + look.x * 2.8,
                this.getY() + this.getBbHeight() * 0.78 + look.y * 1.5,
                this.getZ() + look.z * 2.8
        );
    }

    public boolean canBreakBlocks() {
        return MushokuConfig.RED_DRAGON_BREAK_BLOCKS.get()
                && this.level() instanceof ServerLevel serverLevel
                && serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    public void breakObstructingBlocks(double inflateAmount) {
        if (!canBreakBlocks()) return;
        AABB box = this.getBoundingBox().inflate(inflateAmount);
        Vec3 forward = this.getLookAngle().scale(1.8);
        AABB forwardBox = box.move(forward.x, Math.max(-0.5, forward.y), forward.z);
        breakBlocksInAABB(forwardBox);
    }

    public void breakBlocksInAABB(AABB area) {
        if (!canBreakBlocks()) return;
        int minX = Mth.floor(area.minX);
        int minY = Mth.floor(area.minY);
        int minZ = Mth.floor(area.minZ);
        int maxX = Mth.floor(area.maxX);
        int maxY = Mth.floor(area.maxY);
        int maxZ = Mth.floor(area.maxZ);
        boolean brokeAny = false;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (com.mushokucraft.dungeon.DungeonProtectionHandler.isProtectedDungeonPos(this.level(), pos)) {
                        continue;
                    }
                    BlockState state = this.level().getBlockState(pos);
                    if (!state.isAir() && !state.liquid()) {
                        float speed = state.getDestroySpeed(this.level(), pos);
                        if (speed >= 0.0F && speed < 25.0F) {
                            this.level().destroyBlock(pos, false, this);
                            brokeAny = true;
                        }
                    }
                }
            }
        }
        if (brokeAny) {
            this.playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.4F, 0.6F);
        }
    }

    public void performFireBreathTick(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        Vec3 mouth = getMouthPosition();
        Vec3 targetCenter = target.getBoundingBox().getCenter();
        Vec3 dir = targetCenter.subtract(mouth).normalize();

        // Rotate smoothly toward target
        double yaw = Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0;
        this.setYRot((float) yaw);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();

        double range = 22.0;
        AABB coneBox = new AABB(mouth, mouth.add(dir.scale(range))).inflate(4.5);
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, coneBox, e -> e != this && e.isAlive());
        float dmg = MushokuConfig.RED_DRAGON_FIRE_BREATH_DAMAGE.get().floatValue();
        if (isEnraged()) dmg *= 1.3F;

        for (LivingEntity victim : victims) {
            Vec3 toVictim = victim.getBoundingBox().getCenter().subtract(mouth);
            double dist = toVictim.length();
            if (dist <= range && toVictim.normalize().dot(dir) > 0.82) {
                victim.hurt(this.damageSources().mobAttack(this), dmg);
                victim.igniteForSeconds(6);
            }
        }

        // Ignite / melt cover blocks along the breath ray
        if (canBreakBlocks() && this.tickCount % 6 == 0) {
            for (double d = 4.0; d <= range; d += 3.0) {
                BlockPos hitPos = BlockPos.containing(mouth.add(dir.scale(d)));
                if (com.mushokucraft.dungeon.DungeonProtectionHandler.isProtectedDungeonPos(serverLevel, hitPos)) {
                    continue;
                }
                BlockState bs = serverLevel.getBlockState(hitPos);
                if (!bs.isAir() && bs.getDestroySpeed(serverLevel, hitPos) >= 0 && bs.getDestroySpeed(serverLevel, hitPos) < 10.0F) {
                    serverLevel.destroyBlock(hitPos, false, this);
                } else if (bs.isAir() && BaseFireBlock.canBePlacedAt(serverLevel, hitPos, this.getDirection())) {
                    serverLevel.setBlockAndUpdate(hitPos, BaseFireBlock.getState(serverLevel, hitPos));
                }
            }
        }
    }

    public void shootDragonFireball(LivingEntity target) {
        if (this.level().isClientSide()) return;
        Vec3 mouth = getMouthPosition();
        // Predictive lead on moving targets
        Vec3 predicted = target.getBoundingBox().getCenter().add(target.getDeltaMovement().scale(8.0));
        Vec3 dir = predicted.subtract(mouth).normalize();

        LargeFireball fireball = new LargeFireball(this.level(), this, dir, isEnraged() ? 3 : 2);
        fireball.setPos(mouth.x, mouth.y, mouth.z);
        this.level().addFreshEntity(fireball);
        this.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 2.0F, 0.85F);
    }

    public void performWingSlamAoE() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        double radius = 7.0;
        AABB area = this.getBoundingBox().inflate(radius, 3.5, radius);
        List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != this && e.isAlive());
        float dmg = MushokuConfig.RED_DRAGON_ATTACK_DAMAGE.get().floatValue() * 0.8F;
        for (LivingEntity victim : nearby) {
            victim.hurt(this.damageSources().mobAttack(this), dmg);
            Vec3 push = victim.position().subtract(this.position()).normalize().scale(1.8).add(0, 0.65, 0);
            victim.push(push.x, push.y, push.z);
        }
        serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0, this.getZ(), 2, 1.5, 0.5, 1.5, 0.0);
        this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 2.2F, 0.8F);
        breakObstructingBlocks(1.5);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity living) {
            if (!isEdiblePreyType(living)) {
                living.igniteForSeconds(5);
            }
            Vec3 push = living.position().subtract(this.position()).normalize().scale(1.1);
            living.push(push.x, 0.35, push.z);
        }
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte) 4);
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
    public boolean hurt(DamageSource source, float amount) {
        boolean hit = super.hurt(source, amount);
        if (hit && !this.level().isClientSide() && this.isGrounded() && source.getEntity() instanceof LivingEntity attacker) {
            if (this.distanceToSqr(attacker) > 144.0D) {
                // Anti-ranged cheese: take off immediately when sniped from afar
                this.beginTakeoff();
            }
        }
        return hit;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("FlightState", getFlightState());
        tag.putFloat("DragonHunger", getHunger());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("FlightState")) {
            setFlightState(tag.getByte("FlightState"));
        }
        if (tag.contains("DragonHunger")) {
            setHunger(tag.getFloat("DragonHunger"));
        }
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDER_DRAGON_DEATH;
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime == DEATH_ANIM_TICKS) {
            if (!this.level().isClientSide()) {
                DeadRedDragonEntity deadDragon = new DeadRedDragonEntity(
                        com.mushokucraft.init.ModEntities.DEAD_RED_DRAGON.get(), this.level());
                deadDragon.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                deadDragon.setYBodyRot(this.yBodyRot);
                deadDragon.setYHeadRot(this.yHeadRot);
                this.level().addFreshEntity(deadDragon);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    @Override
    protected float getSoundVolume() {
        return 2.2F;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, event -> {
            if (this.isDeadOrDying()) {
                return event.setAndContinue(DEATH_ANIM);
            }
            if (this.isBreathingFire()) {
                return event.setAndContinue(FIRE_BREATH_ANIM);
            }
            byte flightState = this.getFlightState();
            if (flightState == STATE_TAKING_OFF) {
                return event.setAndContinue(TAKEOFF_ANIM);
            }
            if (flightState == STATE_LANDING) {
                int groundY = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.blockPosition().getX(), this.blockPosition().getZ());
                if (this.getY() - groundY > 5.0D) {
                    return event.setAndContinue(FLY_ANIM);
                }
                return event.setAndContinue(LAND_ANIM);
            }
            if (flightState == STATE_FLYING) {
                return event.setAndContinue(FLY_ANIM);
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

    static class DragonMoveControl extends MoveControl {
        private final RedDragonEntity dragon;

        public DragonMoveControl(RedDragonEntity dragon) {
            super(dragon);
            this.dragon = dragon;
        }

        @Override
        public void tick() {
            if (!dragon.isAirborneState()) {
                super.tick();
                return;
            }
            if (dragon.getFlightState() != STATE_FLYING) {
                this.operation = Operation.WAIT;
                return;
            }
            if (this.operation != Operation.MOVE_TO) {
                return;
            }
            Vec3 diff = new Vec3(this.wantedX - dragon.getX(), this.wantedY - dragon.getY(), this.wantedZ - dragon.getZ());
            double dist = diff.length();
            if (dist < 1.5D) {
                this.operation = Operation.WAIT;
                return;
            }
            double speed = this.speedModifier * dragon.getAttributeValue(Attributes.FLYING_SPEED);
            Vec3 step = diff.scale(speed / dist);
            dragon.setDeltaMovement(dragon.getDeltaMovement().lerp(step, 0.25D));

            float targetYaw = (float) (Mth.atan2(diff.z, diff.x) * (180.0 / Math.PI)) - 90.0F;
            dragon.setYRot(this.rotlerp(dragon.getYRot(), targetYaw, 12.0F));
            dragon.yBodyRot = dragon.getYRot();
        }
    }

    static class DragonCombatGoal extends Goal {
        private final RedDragonEntity dragon;
        private double strafeAngle = 0.0;

        public DragonCombatGoal(RedDragonEntity dragon) {
            this.dragon = dragon;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = dragon.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void stop() {
            dragon.setBreathingFire(false);
            dragon.diveTicks = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = dragon.getTarget();
            if (target == null || !target.isAlive()) {
                dragon.setBreathingFire(false);
                return;
            }

            dragon.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSqr = dragon.distanceToSqr(target);
            double dist = Math.sqrt(distSqr);
            boolean enraged = dragon.isEnraged();
            double cdMult = enraged ? 0.65 : 1.0;

            // Active Fire Breath execution
            if (dragon.isBreathingFire()) {
                dragon.fireBreathTicks--;
                if (dragon.fireBreathTicks % 4 == 0) {
                    dragon.performFireBreathTick(target);
                }
                if (dragon.fireBreathTicks <= 0 || dist > 26.0) {
                    dragon.setBreathingFire(false);
                }
                return;
            }

            // Active Dive Slam execution
            if (dragon.diveTicks > 0) {
                dragon.diveTicks--;
                dragon.getMoveControl().setWantedPosition(target.getX(), target.getY() + 1.0, target.getZ(), 1.65D);
                dragon.breakObstructingBlocks(1.2D);
                if (dist <= 5.5 || dragon.diveTicks <= 0) {
                    dragon.diveTicks = 0;
                    dragon.performWingSlamAoE();
                    dragon.doHurtTarget(target);
                }
                return;
            }

            // Hunting edible prey: land on the ground and attack with claw/melee only
            boolean isHuntingPrey = !(target instanceof Player)
                    && dragon.getLastHurtByMob() != target
                    && isEdiblePrey(target);
            if (isHuntingPrey) {
                double horizDist = Math.hypot(target.getX() - dragon.getX(), target.getZ() - dragon.getZ());
                if (dragon.isFlying()) {
                    if (horizDist <= 12.0D) {
                        dragon.beginLanding();
                    } else {
                        dragon.getMoveControl().setWantedPosition(target.getX(), target.getY() + 3.0D, target.getZ(), 1.25D);
                    }
                } else if (dragon.getFlightState() == STATE_LANDING) {
                    double dx = target.getX() - dragon.getX();
                    double dz = target.getZ() - dragon.getZ();
                    double len = Math.hypot(dx, dz);
                    if (len > 2.0D) {
                        dragon.setDeltaMovement(dx / len * 0.28D, dragon.getDeltaMovement().y, dz / len * 0.28D);
                    }
                } else if (dragon.isGrounded()) {
                    if (horizDist > 26.0D || target.getY() - dragon.getY() > 5.0D) {
                        dragon.beginTakeoff();
                        return;
                    }
                    dragon.getNavigation().moveTo(target, 1.25D);
                    if (dist <= 5.8D && dragon.meleeCooldown <= 0) {
                        dragon.doHurtTarget(target);
                        dragon.meleeCooldown = 22;
                    }
                }
                return;
            }

            // Anti-pillar / anti-distance check: take off if target is elevated or far
            double heightDiff = target.getY() - dragon.getY();
            if (dragon.isGrounded() && (heightDiff > 3.5 || dist > 16.0 || dragon.phaseTimerTicks <= 0)) {
                dragon.beginTakeoff();
            } else if (dragon.isFlying() && dragon.phaseTimerTicks <= 0 && dist < 14.0 && heightDiff <= 2.0 && dragon.random.nextInt(40) == 0) {
                dragon.beginLanding();
            }

            // Wing Slam AoE if surrounded or target is hugging under/behind
            if (dragon.wingSlamCooldown <= 0 && dist <= 6.0) {
                dragon.performWingSlamAoE();
                dragon.wingSlamCooldown = (int) (140 * cdMult);
                if (dragon.isGrounded() && dragon.random.nextBoolean()) {
                    dragon.beginTakeoff();
                }
                return;
            }

            // Fire Breath attack (mid-range)
            if (dragon.fireBreathCooldown <= 0 && dist >= 5.0 && dist <= 22.0) {
                dragon.setBreathingFire(true);
                dragon.fireBreathTicks = 52; // 2.6s animation
                dragon.fireBreathCooldown = (int) (160 * cdMult);
                dragon.playSound(SoundEvents.ENDER_DRAGON_GROWL, 2.0F, 0.9F);
                return;
            }

            // Dive Slam (airborne mid/long range)
            if (dragon.isFlying() && dragon.diveCooldown <= 0 && dist >= 13.0 && dist <= 36.0) {
                dragon.diveTicks = 35;
                dragon.diveCooldown = (int) (180 * cdMult);
                dragon.playSound(SoundEvents.ENDER_DRAGON_FLAP, 2.0F, 0.65F);
                return;
            }

            // Aerial Fireball Barrage
            if (dragon.isFlying() && dragon.fireballCooldown <= 0 && dist >= 12.0 && dist <= 55.0) {
                dragon.shootDragonFireball(target);
                dragon.fireballCooldown = (int) (75 * cdMult);
            }

            // Melee Bite/Claw
            if (dist <= 5.8 && dragon.meleeCooldown <= 0) {
                dragon.doHurtTarget(target);
                dragon.meleeCooldown = (int) (24 * cdMult);
            }

            // Movement: airborne circling/closing vs ground chase
            if (dragon.isFlying()) {
                strafeAngle += 0.06;
                double orbitRadius = dist > 16.0 ? 4.0 : 9.0;
                double tx = target.getX() + Math.cos(strafeAngle) * orbitRadius;
                double tz = target.getZ() + Math.sin(strafeAngle) * orbitRadius;
                double ty = target.getY() + (dist > 14.0 ? 7.0 : 4.5);
                dragon.getMoveControl().setWantedPosition(tx, ty, tz, enraged ? 1.35D : 1.15D);
            } else if (dragon.isGrounded()) {
                dragon.getNavigation().moveTo(target, enraged ? 1.35D : 1.15D);
            }
        }
    }

    static class DragonFlightPatrolGoal extends Goal {
        private final RedDragonEntity dragon;
        private Vec3 targetPos = null;
        private int repathTicks = 0;

        public DragonFlightPatrolGoal(RedDragonEntity dragon) {
            this.dragon = dragon;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return dragon.getTarget() == null;
        }

        @Override
        public void tick() {
            if (dragon.isGrounded()) {
                // Predominantly flies: take off once brief ground rest ends
                if (dragon.phaseTimerTicks <= 0) {
                    dragon.beginTakeoff();
                }
                return;
            }

            if (dragon.getFlightState() != STATE_FLYING) {
                // Do not override vertical velocity during takeoff/landing transitions
                return;
            }

            if (dragon.phaseTimerTicks <= 0 && dragon.random.nextInt(80) == 0) {
                dragon.beginLanding();
                return;
            }

            repathTicks--;
            if (targetPos == null || repathTicks <= 0 || dragon.position().distanceToSqr(targetPos) < 25.0D) {
                double angle = dragon.random.nextDouble() * Math.PI * 2.0;
                double dist = 20.0 + dragon.random.nextDouble() * 28.0;
                double nx = dragon.getX() + Math.cos(angle) * dist;
                double nz = dragon.getZ() + Math.sin(angle) * dist;
                int groundY = dragon.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(nx), Mth.floor(nz));
                double ny = Math.max(groundY + 14.0 + dragon.random.nextDouble() * 14.0, 72.0);
                targetPos = new Vec3(nx, ny, nz);
                repathTicks = 100;
            }
            dragon.getMoveControl().setWantedPosition(targetPos.x, targetPos.y, targetPos.z, 1.0D);
        }
    }
}
