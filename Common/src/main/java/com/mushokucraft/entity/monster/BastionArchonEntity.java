package com.mushokucraft.entity.monster;

import com.mushokucraft.init.ModEffects;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.entity.DisturbMagicEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Barrier Dungeon Floor 3 Boss: Bastion Archon.
 * Ancient Kekkai juggernaut wielding a halberd-hammer, tower shield, radial shockwaves,
 * Barrier Snares, and an Impervious Dome shield phased at 70% and 35% HP anchored by destroyable Barrier Pylons.
 */
public class BastionArchonEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation SHIELD_UP_ANIM = RawAnimation.begin().thenLoop("shield_up");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation CAST_ANIM = RawAnimation.begin().thenPlay("cast");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_CAST = 5;

    private static final EntityDataAccessor<Boolean> DATA_DOME_ACTIVE =
            SynchedEntityData.defineId(BastionArchonEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.YELLOW,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private final List<UUID> activePylonIds = new ArrayList<>();
    private boolean phase70Triggered = false;
    private boolean phase35Triggered = false;
    private int domeTimerTicks = 0;
    private int staggerTicks = 0;
    private int shockwaveCooldown = 100;
    private int snareCooldown = 120;
    private int chargeCooldown = 80;
    private int pendingShockwaveTicks = 0;

    public BastionArchonEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 140;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0D)
                .add(Attributes.ATTACK_DAMAGE, 19.0D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DOME_ACTIVE, false);
    }

    public boolean isDomeActive() {
        return this.entityData.get(DATA_DOME_ACTIVE);
    }

    private void setDomeActive(boolean active) {
        this.entityData.set(DATA_DOME_ACTIVE, active);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.20D, false) {
            @Override
            public boolean canUse() {
                return !BastionArchonEntity.this.isDomeActive()
                        && BastionArchonEntity.this.staggerTicks <= 0
                        && BastionArchonEntity.this.pendingShockwaveTicks <= 0
                        && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !BastionArchonEntity.this.isDomeActive()
                        && BastionArchonEntity.this.staggerTicks <= 0
                        && BastionArchonEntity.this.pendingShockwaveTicks <= 0
                        && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.65D) {
            @Override
            public boolean canUse() {
                return !BastionArchonEntity.this.isDomeActive()
                        && BastionArchonEntity.this.staggerTicks <= 0
                        && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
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

    public void onPylonDestroyed(UUID pylonUuid) {
        this.activePylonIds.remove(pylonUuid);
        if (this.isDomeActive() && this.activePylonIds.isEmpty() && this.level() instanceof ServerLevel serverLevel) {
            breakImperviousDome(serverLevel);
        }
    }

    private void breakImperviousDome(ServerLevel serverLevel) {
        this.setDomeActive(false);
        this.domeTimerTicks = 0;
        this.staggerTicks = 50;
        this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 1.0F, 0.7F);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.3F, 0.8F);
        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.8D, this.getZ(),
                36, 1.4D, 1.4D, 1.4D, 0.16D);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (this.isDeadOrDying() || this.isInvulnerableTo(source)) {
            return super.hurt(source, amount);
        }

        float finalAmount = amount;
        boolean isDisturb = source.getDirectEntity() instanceof DisturbMagicEntity
                || source.getEntity() instanceof DisturbMagicEntity;

        if (this.staggerTicks > 0) {
            finalAmount *= 1.2F;
        } else if (this.isDomeActive()) {
            if (isDisturb && this.level() instanceof ServerLevel serverLevel) {
                finalAmount *= 0.45F;
                damageRandomLivePylon(serverLevel, 16.0F);
            } else {
                finalAmount *= 0.15F;
                if (this.level() instanceof ServerLevel sl) {
                    sl.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.9F, 0.75F);
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.8D, this.getZ(),
                            10, 0.9D, 0.9D, 0.9D, 0.08D);
                }
            }
        }

        return super.hurt(source, finalAmount);
    }

    private void damageRandomLivePylon(ServerLevel serverLevel, float damage) {
        for (UUID id : new ArrayList<>(this.activePylonIds)) {
            Entity e = serverLevel.getEntity(id);
            if (e instanceof BarrierPylonEntity pylon && pylon.isAlive()) {
                pylon.hurt(this.damageSources().magic(), damage);
                break;
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(Math.max(0.0F, this.getHealth() / this.getMaxHealth()));

        if (!(this.level() instanceof ServerLevel serverLevel) || !this.isAlive()) {
            return;
        }

        if (this.staggerTicks > 0) {
            this.staggerTicks--;
            this.getNavigation().stop();
            return;
        }

        float hpRatio = this.getHealth() / this.getMaxHealth();
        if (!this.phase70Triggered && hpRatio <= 0.70F && !this.isDomeActive()) {
            this.phase70Triggered = true;
            activateImperviousDome(serverLevel, 2);
        } else if (!this.phase35Triggered && hpRatio <= 0.35F && !this.isDomeActive()) {
            this.phase35Triggered = true;
            activateImperviousDome(serverLevel, 3);
        }

        if (this.isDomeActive()) {
            this.getNavigation().stop();
            this.domeTimerTicks++;

            if (this.domeTimerTicks % 5 == 0) {
                Iterator<UUID> it = this.activePylonIds.iterator();
                while (it.hasNext()) {
                    Entity e = serverLevel.getEntity(it.next());
                    if (!(e instanceof BarrierPylonEntity pylon) || !pylon.isAlive()) {
                        it.remove();
                    }
                }
                if (this.activePylonIds.isEmpty() || this.domeTimerTicks > 700) {
                    discardLivePylons(serverLevel);
                    breakImperviousDome(serverLevel);
                    return;
                }
            }

            if (this.domeTimerTicks % 45 == 0) {
                // Periodic predictive snare while shielded so ranged/caster fights stay active
                LivingEntity target = this.getTarget();
                if (target != null && target.isAlive()) {
                    spawnPredictedSnare(serverLevel, target, 12.0D, 0.4D, 2.1F, 7.0F, 16, 55);
                }
            }
            return;
        }

        if (this.shockwaveCooldown > 0) this.shockwaveCooldown--;
        if (this.snareCooldown > 0) this.snareCooldown--;
        if (this.chargeCooldown > 0) this.chargeCooldown--;

        if (this.pendingShockwaveTicks > 0) {
            this.pendingShockwaveTicks--;
            this.getNavigation().stop();
            if (this.tickCount % 2 == 0) {
                serverLevel.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 1.5D, this.getZ(),
                        12, 1.1D, 0.8D, 1.1D, 0.1D);
            }
            if (this.pendingShockwaveTicks == 0) {
                executeShockwave(serverLevel);
            }
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        double distSqr = this.distanceToSqr(target);
        if (this.shockwaveCooldown <= 0 && distSqr <= 42.25D) {
            this.pendingShockwaveTicks = 10;
            this.shockwaveCooldown = 125 + this.random.nextInt(25);
            serverLevel.broadcastEntityEvent(this, EVENT_CAST);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.2F, 0.8F);
        } else if (this.snareCooldown <= 0 && distSqr <= 400.0D && this.hasLineOfSight(target)) {
            this.snareCooldown = 125 + this.random.nextInt(25);
            serverLevel.broadcastEntityEvent(this, EVENT_CAST);
            spawnPredictedSnare(serverLevel, target, 12.0D, 0.3D, 2.2F, 7.5F, 16, 60);
            spawnPredictedSnare(serverLevel, target, 7.0D, 2.2D, 2.0F, 6.5F, 18, 60);
        } else if (this.chargeCooldown <= 0 && this.onGround() && distSqr >= 25.0D && distSqr <= 256.0D && this.hasLineOfSight(target)) {
            Vec3 toTarget = target.position().subtract(this.position());
            Vec3 horiz = new Vec3(toTarget.x, 0.0D, toTarget.z);
            if (horiz.lengthSqr() > 1.0E-4D) {
                Vec3 impulse = horiz.normalize().scale(1.25D);
                this.setDeltaMovement(impulse.x, 0.25D, impulse.z);
                this.hurtMarked = true;
                this.lookAt(target, 180.0F, 45.0F);
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, false, false, true));
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.9F, 0.85F);
                serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.0D, this.getZ(),
                        16, 0.6D, 0.5D, 0.6D, 0.1D);
                this.chargeCooldown = 105 + this.random.nextInt(25);
            }
        }
    }

    private void spawnPredictedSnare(ServerLevel serverLevel, LivingEntity target, double leadTicks,
                                     double jitter, float radius, float damage, int telegraphTicks, int durationTicks) {
        Vec3 pos = DungeonMobUtils.predictGroundTarget(serverLevel, target, leadTicks, 4.0D, jitter);
        BarrierSnareEntity snare = new BarrierSnareEntity(ModEntities.BARRIER_SNARE.get(), serverLevel);
        snare.moveTo(pos.x, pos.y + 0.02D, pos.z, 0.0F, 0.0F);
        snare.configure(this, radius, damage, telegraphTicks, durationTicks);
        serverLevel.addFreshEntity(snare);
    }

    private void activateImperviousDome(ServerLevel serverLevel, int pylonCount) {
        discardLivePylons(serverLevel);
        this.setDomeActive(true);
        this.domeTimerTicks = 0;

        serverLevel.playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.4F, 0.65F);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.HOSTILE, 1.0F, 0.7F);
        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.8D, this.getZ(),
                30, 1.4D, 1.4D, 1.4D, 0.1D);

        for (int i = 0; i < pylonCount; i++) {
            BarrierPylonEntity pylon = new BarrierPylonEntity(ModEntities.BARRIER_PYLON.get(), serverLevel);
            double baseAngle = (Math.PI * 2.0D * i) / pylonCount + this.random.nextDouble() * 0.6D;
            Vec3 pos = null;
            double[] yOffsets = {0.5D, -0.5D, 1.2D};
            outer:
            for (int attempt = 0; attempt < 10; attempt++) {
                double a = baseAngle + attempt * 0.55D;
                double r = 4.8D + (attempt % 4) * 0.6D;
                double cx = this.getX() + Math.cos(a) * r;
                double cz = this.getZ() + Math.sin(a) * r;
                for (double dy : yOffsets) {
                    double cy = Math.floor(this.getY()) + dy;
                    if (DungeonMobUtils.canFloatAt(serverLevel, pylon, cx, cy, cz, this, true)) {
                        pos = new Vec3(cx, cy, cz);
                        break outer;
                    }
                }
            }
            if (pos == null) {
                Vec3 fallback = DungeonMobUtils.findSafeArenaPoint(serverLevel, pylon, this.getX(), this.getY(), this.getZ(), 2.5D, 6.5D, 14);
                if (fallback != null) {
                    pos = fallback.add(0.0D, 0.5D, 0.0D);
                }
            }
            if (pos == null) {
                pos = new Vec3(this.getX(), this.getY() + 0.9D, this.getZ());
            }

            pylon.moveTo(pos.x, pos.y, pos.z, this.random.nextFloat() * 360.0F, 0.0F);
            pylon.setOwnerUuid(this.getUUID());
            pylon.setVisualPhase((float) i * 2.1F);
            serverLevel.addFreshEntity(pylon);
            this.activePylonIds.add(pylon.getUUID());
        }
    }

    private boolean isValidAoeTarget(LivingEntity e) {
        if (!e.isAlive() || e == this || e instanceof Monster
                || e instanceof BarrierPylonEntity || e instanceof ArmorStand) {
            return false;
        }
        if (e.isSpectator() || (e instanceof Player p && p.isCreative())) {
            return false;
        }
        return !this.isAlliedTo(e);
    }

    private void executeShockwave(ServerLevel serverLevel) {
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.9F, 1.15F);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.1F, 0.75F);
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.8D, this.getZ(),
                40, 2.8D, 0.5D, 2.8D, 0.16D);
        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.0D, this.getZ(),
                24, 2.5D, 0.6D, 2.5D, 0.12D);

        AABB area = this.getBoundingBox().inflate(6.5D, 2.5D, 6.5D);
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, area, this::isValidAoeTarget);
        for (LivingEntity victim : victims) {
            if (this.distanceToSqr(victim) <= 42.25D) {
                victim.hurt(this.damageSources().indirectMagic(this, this), 13.0F);
                victim.addEffect(new MobEffectInstance(ModEffects.holder(ModEffects.MANA_BURNOUT), 50, 0));
                Vec3 away = victim.position().subtract(this.position());
                if (away.lengthSqr() < 1.0E-4D) away = new Vec3(1.0D, 0.0D, 0.0D);
                away = away.normalize();
                victim.push(away.x * 1.45D, 0.42D, away.z * 1.45D);
                victim.hurtMarked = true;
            }
        }
    }

    private void discardLivePylons(ServerLevel serverLevel) {
        for (UUID id : this.activePylonIds) {
            Entity e = serverLevel.getEntity(id);
            if (e != null && e.isAlive()) {
                e.discard();
            }
        }
        this.activePylonIds.clear();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (this.staggerTicks > 0 || this.isDomeActive() || this.pendingShockwaveTicks > 0) {
            return false;
        }
        boolean hurt = super.doHurtTarget(target);
        if (hurt && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EVENT_ATTACK);
            if (this.level() instanceof ServerLevel serverLevel) {
                // Wide halberd cleave hits adjacent players in front
                AABB cleaveBox = this.getBoundingBox().inflate(2.4D, 1.0D, 2.4D);
                for (LivingEntity other : serverLevel.getEntitiesOfClass(LivingEntity.class, cleaveBox,
                        e -> e != target && this.isValidAoeTarget(e))) {
                    if (this.distanceToSqr(other) <= 12.25D) {
                        other.hurt(this.damageSources().mobAttack(this), 9.0F);
                    }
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
    public void die(DamageSource cause) {
        super.die(cause);
        this.bossEvent.setProgress(0.0F);
        this.setDomeActive(false);
        if (this.level() instanceof ServerLevel serverLevel) {
            discardLivePylons(serverLevel);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.level() instanceof ServerLevel serverLevel) {
            this.bossEvent.removeAllPlayers();
            if (reason.shouldDestroy()) {
                discardLivePylons(serverLevel);
            }
        }
        super.remove(reason);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= 30 && !this.isRemoved()) {
            if (!this.level().isClientSide()) {
                this.bossEvent.removeAllPlayers();
                DeadBastionArchonEntity dead = new DeadBastionArchonEntity(ModEntities.DEAD_BASTION_ARCHON.get(), this.level());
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
        tag.putBoolean("DomeActive", this.isDomeActive());
        tag.putBoolean("Phase70Triggered", this.phase70Triggered);
        tag.putBoolean("Phase35Triggered", this.phase35Triggered);
        tag.putInt("DomeTimerTicks", this.domeTimerTicks);
        tag.putInt("StaggerTicks", this.staggerTicks);
        ListTag pylonList = new ListTag();
        for (UUID id : this.activePylonIds) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Id", id);
            pylonList.add(entry);
        }
        tag.put("ActivePylons", pylonList);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("DomeActive")) this.setDomeActive(tag.getBoolean("DomeActive"));
        if (tag.contains("Phase70Triggered")) this.phase70Triggered = tag.getBoolean("Phase70Triggered");
        if (tag.contains("Phase35Triggered")) this.phase35Triggered = tag.getBoolean("Phase35Triggered");
        if (tag.contains("DomeTimerTicks")) this.domeTimerTicks = tag.getInt("DomeTimerTicks");
        if (tag.contains("StaggerTicks")) this.staggerTicks = tag.getInt("StaggerTicks");
        this.activePylonIds.clear();
        if (tag.contains("ActivePylons", Tag.TAG_LIST)) {
            ListTag list = tag.getList("ActivePylons", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag entry = list.getCompound(i);
                if (entry.hasUUID("Id")) {
                    this.activePylonIds.add(entry.getUUID("Id"));
                }
            }
        }
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, event -> {
            if (this.isDeadOrDying()) {
                return event.setAndContinue(DEATH_ANIM);
            }
            if (this.isDomeActive()) {
                return event.setAndContinue(SHIELD_UP_ANIM);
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
