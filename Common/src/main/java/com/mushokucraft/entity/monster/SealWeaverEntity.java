package com.mushokucraft.entity.monster;

import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.init.ModEffects;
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

import java.util.List;

/**
 * Barrier Dungeon Beast #2: Seal Weaver.
 * Kekkai ritualist that supports allies with Resistance wards, casts telegraphed Barrier Snare traps,
 * and siphons player Mana while inflicting Mana Burnout.
 */
public class SealWeaverEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation CAST_ANIM = RawAnimation.begin().thenPlay("cast");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_CAST = 5;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int snareCooldown = 45;
    private int drainCooldown = 100;
    private int auraCooldown = 30;
    private int castWindupTicks = 0;
    private int pendingCastMode = 0; // 1 = BarrierSnare, 2 = ManaDrain

    public SealWeaverEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 22;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 44.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.95D, false) {
            @Override
            public boolean canUse() {
                return !SealWeaverEntity.this.shouldPauseMelee() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !SealWeaverEntity.this.shouldPauseMelee() && super.canContinueToUse();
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

        if (this.snareCooldown > 0) this.snareCooldown--;
        if (this.drainCooldown > 0) this.drainCooldown--;
        if (this.auraCooldown > 0) this.auraCooldown--;

        // Ally protective ward pulse
        if (this.auraCooldown <= 0) {
            this.auraCooldown = 60;
            List<Monster> allies = serverLevel.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(12.0D),
                    m -> m != this && m.isAlive() && (m instanceof LivingAegisEntity || m instanceof BastionArchonEntity || m instanceof SealWeaverEntity));
            int buffed = 0;
            for (Monster ally : allies) {
                ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, false, false, true));
                Vec3 from = this.position().add(0.0D, 1.4D, 0.0D);
                Vec3 to = ally.position().add(0.0D, 1.3D, 0.0D);
                for (int i = 1; i <= 4; i++) {
                    Vec3 p = from.lerp(to, i / 5.0D);
                    serverLevel.sendParticles(ParticleTypes.ENCHANT, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
                }
                if (++buffed >= 3) break;
            }
        }

        LivingEntity target = this.getTarget();
        if (this.castWindupTicks > 0) {
            this.castWindupTicks--;
            this.getNavigation().stop();
            if (target != null) {
                this.getLookControl().setLookAt(target, 30.0F, 30.0F);
                if (this.pendingCastMode == 2 && this.tickCount % 2 == 0) {
                    Vec3 from = this.position().add(0.0D, 1.35D, 0.0D);
                    Vec3 to = target.position().add(0.0D, 1.0D, 0.0D);
                    for (int i = 1; i <= 6; i++) {
                        Vec3 p = from.lerp(to, i / 7.0D);
                        serverLevel.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.04D, 0.04D, 0.04D, 0.0D);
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

        // Hold comfortable support/casting distance when possible
        if (distSqr >= 25.0D && distSqr <= 169.0D && (this.snareCooldown > 0 || this.drainCooldown > 0)) {
            this.getNavigation().stop();
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }

        boolean los = this.hasLineOfSight(target);
        if (this.snareCooldown <= 0 && distSqr <= 256.0D && los) {
            this.pendingCastMode = 1;
            this.castWindupTicks = 14;
            this.snareCooldown = 110 + this.random.nextInt(30);
            serverLevel.broadcastEntityEvent(this, EVENT_CAST);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.9F, 1.25F);
        } else if (this.drainCooldown <= 0 && distSqr <= 196.0D && los) {
            this.pendingCastMode = 2;
            this.castWindupTicks = 16;
            this.drainCooldown = 135 + this.random.nextInt(30);
            serverLevel.broadcastEntityEvent(this, EVENT_CAST);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 0.85F, 1.4F);
        }
    }

    private void executePendingCast(ServerLevel serverLevel, LivingEntity target) {
        int mode = this.pendingCastMode;
        this.pendingCastMode = 0;
        if (target == null || !target.isAlive()) {
            return;
        }
        if (mode == 1) {
            BarrierSnareEntity snare = new BarrierSnareEntity(ModEntities.BARRIER_SNARE.get(), serverLevel);
            double groundY = DungeonMobUtils.snapToGround(serverLevel, target.getX(), target.getY(), target.getZ(), 4);
            snare.moveTo(target.getX(), groundY + 0.02D, target.getZ(), 0.0F, 0.0F);
            snare.configure(this, 1.7F, 5.5F, 22, 55);
            serverLevel.addFreshEntity(snare);
        } else if (mode == 2 && this.distanceToSqr(target) <= 256.0D && this.hasLineOfSight(target)) {
            if (target instanceof Player player) {
                PlayerMasteryData data = PlayerMasteryProvider.get(player);
                if (data != null && data.getMana() > 0.0F) {
                    float drain = Math.min(data.getMana(), 35.0F);
                    if (drain > 0.0F) {
                        data.consumeMana(drain);
                        PlayerMasteryProvider.sync(player);
                    }
                }
            }
            target.hurt(this.damageSources().indirectMagic(this, this), 4.0F);
            target.addEffect(new MobEffectInstance(ModEffects.holder(ModEffects.MANA_BURNOUT), 60, 0));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            serverLevel.playSound(null, target.blockPosition(), SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 0.85F, 1.5F);
            serverLevel.sendParticles(ParticleTypes.ENCHANT, target.getX(), target.getY() + 1.0D, target.getZ(),
                    16, 0.4D, 0.5D, 0.4D, 0.1D);

            // Siphon drained essence to nearby ally or self
            List<Monster> injured = serverLevel.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(12.0D),
                    m -> m.isAlive() && m.getHealth() < m.getMaxHealth()
                            && (m instanceof LivingAegisEntity || m instanceof BastionArchonEntity || m instanceof SealWeaverEntity || m == this));
            if (!injured.isEmpty()) {
                injured.get(0).heal(4.0F);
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
            return distSqr >= 25.0D && distSqr <= 169.0D && (this.snareCooldown > 0 || this.drainCooldown > 0);
        }
        return false;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EVENT_ATTACK);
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
        if (this.deathTime >= 28 && !this.isRemoved()) {
            if (!this.level().isClientSide()) {
                DeadSealWeaverEntity dead = new DeadSealWeaverEntity(ModEntities.DEAD_SEAL_WEAVER.get(), this.level());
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
