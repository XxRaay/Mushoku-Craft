package com.mushokucraft.entity.monster;

import com.mushokucraft.init.ModDamageTypes;
import com.mushokucraft.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.projectile.Projectile;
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

import java.util.List;

/**
 * Teleportation Dungeon Floor 3 Boss: Manatite Hydra.
 * Tri-headed spatial apex beast with 90% magic resistance and 45% projectile resistance, tail sweeps,
 * telegraphed Spatial Rift barrages, and an enraged blink-dash phase below 50% HP.
 */
public class ManatiteHydraEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation TAIL_SWEEP_ANIM = RawAnimation.begin().thenPlay("tail_sweep");
    private static final RawAnimation RIFT_CAST_ANIM = RawAnimation.begin().thenPlay("rift_cast");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_TAIL_SWEEP = 5;
    private static final byte EVENT_RIFT_CAST = 6;

    private static final EntityDataAccessor<Boolean> DATA_ENRAGED =
            SynchedEntityData.defineId(ManatiteHydraEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private int tailSweepCooldown = 70;
    private int riftCastCooldown = 95;
    private int blinkDashCooldown = 80;
    private int lungeCooldown = 60;
    private int pendingTailSweepTicks = 0;
    private int pendingRiftCastTicks = 0;
    private int pendingFollowupBiteTicks = 0;

    public ManatiteHydraEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 140;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 480.0D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ENRAGED, false);
    }

    public boolean isEnraged() {
        return this.entityData.get(DATA_ENRAGED);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.24D, false) {
            @Override
            public boolean canUse() {
                return ManatiteHydraEntity.this.pendingTailSweepTicks <= 0
                        && ManatiteHydraEntity.this.pendingRiftCastTicks <= 0
                        && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return ManatiteHydraEntity.this.pendingTailSweepTicks <= 0
                        && ManatiteHydraEntity.this.pendingRiftCastTicks <= 0
                        && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.7D));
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

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isDeadOrDying() || this.isInvulnerableTo(source)) {
            return super.hurt(source, amount);
        }
        float adjusted = amount;
        boolean isResisted = false;
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            boolean isMagic = source.is(DamageTypeTags.WITCH_RESISTANT_TO)
                    || source.is(ModDamageTypes.MAGIC);
            boolean isProjectile = source.is(DamageTypeTags.IS_PROJECTILE)
                    || source.getDirectEntity() instanceof Projectile;
            if (isMagic) {
                adjusted *= 0.10F; // 90% Manatite magic resistance
                isResisted = true;
            } else if (isProjectile) {
                adjusted *= 0.55F; // 45% Manatite projectile resistance
                isResisted = true;
            }
        }
        boolean hit = super.hurt(source, adjusted);
        if (hit && isResisted && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 1.4D, this.getZ(),
                    8, 0.9D, 0.7D, 0.9D, 0.05D);
        }
        return hit;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(Math.max(0.0F, this.getHealth() / this.getMaxHealth()));

        if (!(this.level() instanceof ServerLevel serverLevel) || !this.isAlive()) {
            return;
        }

        // Enter Enraged Phase below 50% HP
        if (!this.isEnraged() && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.entityData.set(DATA_ENRAGED, true);
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 12000, 1, false, false, true));
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.4F, 0.9F);
            serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, this.getX(), this.getY() + 1.5D, this.getZ(),
                    40, 1.4D, 1.0D, 1.4D, 0.12D);
        }

        if (this.tailSweepCooldown > 0) this.tailSweepCooldown--;
        if (this.riftCastCooldown > 0) this.riftCastCooldown--;
        if (this.blinkDashCooldown > 0) this.blinkDashCooldown--;
        if (this.lungeCooldown > 0) this.lungeCooldown--;

        if (this.pendingFollowupBiteTicks > 0) {
            this.pendingFollowupBiteTicks--;
            if (this.pendingFollowupBiteTicks == 0) {
                performSecondaryHeadSnap(serverLevel);
            }
        }

        if (this.pendingTailSweepTicks > 0) {
            this.pendingTailSweepTicks--;
            this.getNavigation().stop();
            if (this.pendingTailSweepTicks == 0) {
                performTailSweep(serverLevel);
            }
            return;
        }

        if (this.pendingRiftCastTicks > 0) {
            this.pendingRiftCastTicks--;
            this.getNavigation().stop();
            if (this.tickCount % 3 == 0) {
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.8D, this.getZ(),
                        10, 1.0D, 0.6D, 1.0D, 0.1D);
            }
            if (this.pendingRiftCastTicks == 0) {
                performRiftBarrage(serverLevel);
            }
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        double distSqr = this.distanceToSqr(target);

        if (this.riftCastCooldown <= 0 && distSqr <= 576.0D) {
            this.pendingRiftCastTicks = 10;
            this.riftCastCooldown = this.isEnraged() ? 90 : 135;
            serverLevel.broadcastEntityEvent(this, EVENT_RIFT_CAST);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.15F, 1.25F);
            return;
        }

        if (this.tailSweepCooldown <= 0 && distSqr <= 23.0D) {
            this.pendingTailSweepTicks = 9;
            this.tailSweepCooldown = this.isEnraged() ? 80 : 105;
            serverLevel.broadcastEntityEvent(this, EVENT_TAIL_SWEEP);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.0F, 0.85F);
            return;
        }

        // Spatial Blink-Dash in all phases to punish kiting; faster cooldown when Enraged
        if (this.blinkDashCooldown <= 0 && distSqr >= 20.0D && distSqr <= 484.0D && this.hasLineOfSight(target)) {
            Vec3 dashPos = DungeonMobUtils.findSafeBehindOrNear(this, target, 2.8D);
            if (dashPos == null) {
                dashPos = DungeonMobUtils.findSafeArenaPoint(serverLevel, this, target.getX(), target.getY(), target.getZ(), 2.0D, 3.8D, 10);
            }
            if (dashPos != null) {
                serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, this.getX(), this.getY() + 1.2D, this.getZ(),
                        24, 0.8D, 0.8D, 0.8D, 0.1D);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.2F, 0.75F);
                this.teleportTo(dashPos.x, dashPos.y, dashPos.z);
                this.lookAt(target, 180.0F, 45.0F);
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, dashPos.x, dashPos.y + 1.2D, dashPos.z,
                        28, 0.9D, 0.8D, 0.9D, 0.15D);
                this.blinkDashCooldown = this.isEnraged() ? 75 : 125;
                this.pendingFollowupBiteTicks = 6;
                return;
            }
        }

        // Lunge leap when kited at mid-range while blink is on cooldown
        if (this.lungeCooldown <= 0 && this.onGround() && distSqr >= 22.0D && distSqr <= 144.0D && this.hasLineOfSight(target)) {
            Vec3 toTarget = target.position().subtract(this.position());
            Vec3 horiz = new Vec3(toTarget.x, 0.0D, toTarget.z);
            if (horiz.lengthSqr() > 1.0E-4D) {
                Vec3 impulse = horiz.normalize().scale(this.isEnraged() ? 1.25D : 1.05D);
                this.setDeltaMovement(impulse.x, 0.36D, impulse.z);
                this.hurtMarked = true;
                this.lookAt(target, 180.0F, 45.0F);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 0.9F, 1.15F);
                serverLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 0.8D, this.getZ(),
                        14, 0.6D, 0.4D, 0.6D, 0.1D);
                this.lungeCooldown = this.isEnraged() ? 55 : 85;
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EVENT_ATTACK);
            this.pendingFollowupBiteTicks = 9;
        }
        return hurt;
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

    private void performSecondaryHeadSnap(ServerLevel serverLevel) {
        AABB frontArc = this.getBoundingBox().inflate(3.4D, 1.5D, 3.4D);
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, frontArc, this::isValidAoeTarget);
        for (LivingEntity victim : victims) {
            if (this.distanceToSqr(victim) <= 17.5D) {
                victim.hurt(this.damageSources().mobAttack(this), this.isEnraged() ? 8.5F : 7.0F);
                serverLevel.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                        8, 0.3D, 0.3D, 0.3D, 0.1D);
                break;
            }
        }
    }

    private void performTailSweep(ServerLevel serverLevel) {
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.3F, 0.7F);
        serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 0.9D, this.getZ(),
                10, 2.2D, 0.3D, 2.2D, 0.0D);
        serverLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 0.8D, this.getZ(),
                26, 2.5D, 0.4D, 2.5D, 0.12D);

        AABB area = this.getBoundingBox().inflate(4.6D, 2.0D, 4.6D);
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, area, this::isValidAoeTarget);
        for (LivingEntity victim : victims) {
            if (this.distanceToSqr(victim) <= 22.0D) {
                victim.hurt(this.damageSources().mobAttack(this), this.isEnraged() ? 13.0F : 11.0F);
                Vec3 away = victim.position().subtract(this.position());
                if (away.lengthSqr() < 1.0E-4D) away = new Vec3(1.0D, 0.0D, 0.0D);
                away = away.normalize();
                victim.push(away.x * 1.25D, 0.38D, away.z * 1.25D);
                victim.hurtMarked = true;
            }
        }
    }

    private void performRiftBarrage(ServerLevel serverLevel) {
        List<Player> players = serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0D),
                p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
        int count = this.isEnraged() ? 4 : 3;
        float dmg = this.isEnraged() ? 13.0F : 10.5F;
        float radius = this.isEnraged() ? 3.3F : 3.0F;

        for (int i = 0; i < count; i++) {
            Vec3 pos;
            if (!players.isEmpty()) {
                Player anchor = players.get(i % players.size());
                double leadTicks = i < players.size() ? 14.0D : 10.0D;
                double jitter = i < players.size() ? 0.3D : 2.8D;
                pos = DungeonMobUtils.predictGroundTarget(serverLevel, anchor, leadTicks, 4.5D, jitter);
            } else {
                pos = DungeonMobUtils.findSafeArenaPoint(serverLevel, this, this.getX(), this.getY(), this.getZ(), 2.5D, 7.5D, 6);
                if (pos == null) continue;
            }
            SpatialRiftEntity rift = new SpatialRiftEntity(ModEntities.SPATIAL_RIFT.get(), serverLevel);
            rift.moveTo(pos.x, pos.y + 0.02D, pos.z, 0.0F, 0.0F);
            rift.configure(this, radius, dmg, 20, 26);
            serverLevel.addFreshEntity(rift);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ATTACK) {
            this.triggerAnim("action", "attack");
            return;
        } else if (id == EVENT_TAIL_SWEEP) {
            this.triggerAnim("action", "tail_sweep");
            return;
        } else if (id == EVENT_RIFT_CAST) {
            this.triggerAnim("action", "rift_cast");
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        this.bossEvent.setProgress(0.0F);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide()) {
            this.bossEvent.removeAllPlayers();
        }
        super.remove(reason);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= 32 && !this.isRemoved()) {
            if (!this.level().isClientSide()) {
                this.bossEvent.removeAllPlayers();
                DeadManatiteHydraEntity dead = new DeadManatiteHydraEntity(ModEntities.DEAD_MANATITE_HYDRA.get(), this.level());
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
        tag.putBoolean("Enraged", this.isEnraged());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Enraged")) {
            this.entityData.set(DATA_ENRAGED, tag.getBoolean("Enraged"));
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
            if (event.isMoving()) {
                return event.setAndContinue(WALK_ANIM);
            }
            return event.setAndContinue(IDLE_ANIM);
        }));

        controllers.add(new AnimationController<>(this, "action", 0, event -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK_ANIM)
                .triggerableAnim("tail_sweep", TAIL_SWEEP_ANIM)
                .triggerableAnim("rift_cast", RIFT_CAST_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
