package com.mushokucraft.entity;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.event.ModGameEvents;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.magic.ServerChargeManager;
import com.mushokucraft.network.SyncWaterGodDomePacket;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class WaterGodDomeEntity extends Entity {

    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(WaterGodDomeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_IS_DOMAIN =
            SynchedEntityData.defineId(WaterGodDomeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_CHARGES =
            SynchedEntityData.defineId(WaterGodDomeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(WaterGodDomeEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private ServerPlayer cachedOwner = null;
    private int channelTicks = 0;
    private int counterCooldown = 0;
    private final Map<UUID, Vec3> lastEnemyPositions = new HashMap<>();

    public WaterGodDomeEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public WaterGodDomeEntity(Level level, ServerPlayer owner, float radius, boolean isDomain, int charges) {
        this(ModEntities.WATER_GOD_DOME.get(), level);
        this.setPos(owner.getX(), owner.getY(), owner.getZ());
        this.setOwner(owner);
        this.setRadius(radius);
        this.setIsDomain(isDomain);
        this.setCharges(charges);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RADIUS, 6.0f);
        builder.define(DATA_IS_DOMAIN, false);
        builder.define(DATA_CHARGES, 3);
        builder.define(DATA_OWNER_UUID, Optional.empty());
    }

    public float getRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    public void setRadius(float r) {
        this.entityData.set(DATA_RADIUS, r);
    }

    public boolean isDomain() {
        return this.entityData.get(DATA_IS_DOMAIN);
    }

    public void setIsDomain(boolean domain) {
        this.entityData.set(DATA_IS_DOMAIN, domain);
    }

    public int getCharges() {
        return this.entityData.get(DATA_CHARGES);
    }

    public void setCharges(int c) {
        this.entityData.set(DATA_CHARGES, c);
    }

    public void setOwner(ServerPlayer owner) {
        this.cachedOwner = owner;
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(owner != null ? owner.getUUID() : null));
    }

    public Optional<UUID> getOwnerUUID() {
        return this.entityData.get(DATA_OWNER_UUID);
    }

    public ServerPlayer getOwner() {
        if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
            return this.cachedOwner;
        }
        Optional<UUID> uuid = getOwnerUUID();
        if (uuid.isPresent() && this.level() instanceof ServerLevel sl) {
            Entity ent = sl.getEntity(uuid.get());
            if (ent instanceof ServerPlayer sp) {
                this.cachedOwner = sp;
                return sp;
            }
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            spawnClientVisuals();
            return;
        }

        ServerPlayer owner = getOwner();
        if (owner == null || !owner.isAlive() || !ServerChargeManager.buttonHeldPlayers.contains(owner.getUUID())) {
            finishDome(false);
            return;
        }

        PlayerMasteryData data = PlayerMasteryProvider.get(owner);
        if (data == null || !(owner.getMainHandItem().getItem() instanceof SwordItem)) {
            finishDome(false);
            return;
        }

        channelTicks++;
        if (counterCooldown > 0) {
            counterCooldown--;
        }

        // Keep owner strictly in rooted stance at dome center
        Vec3 center = this.position();
        owner.teleportTo(center.x, center.y, center.z);
        owner.setDeltaMovement(0.0, Math.min(0.0, owner.getDeltaMovement().y), 0.0);
        owner.hasImpulse = false;

        float r = getRadius();
        boolean domain = isDomain();

        if (domain) {
            // Advanced Domain Mana Drain ramping over 15 seconds (300 ticks) from 2% to 10% max mana / sec
            float ramp = (float) Math.min(1.0, (double) channelTicks / (MushokuConfig.WATER_GOD_DOMAIN_RAMP_SECONDS.get() * 20.0));
            double initialRate = MushokuConfig.WATER_GOD_DOMAIN_INITIAL_MANA_PERCENT.get();
            double maxRate = MushokuConfig.WATER_GOD_DOMAIN_MAX_MANA_PERCENT.get();
            float currentRatePerSec = (float) Mth.lerp(ramp, initialRate, maxRate);
            float manaCostPerTick = (data.getMaxMana() * currentRatePerSec) / 20.0f;

            if (!data.consumeMana(manaCostPerTick)) {
                owner.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.mushokucraft.not_enough_mana"), true);
                finishDome(true);
                return;
            }

            if (channelTicks % 5 == 0) {
                ModGameEvents.syncMana(owner, data);
            }

            // Projectile deflection check
            if (counterCooldown <= 0) {
                checkAndDeflectProjectiles(owner, data, r);
            }
        }

        // Living entity counterattack check
        if (counterCooldown <= 0) {
            checkAndCounterLivingEntities(owner, data, r, domain);
        }

        // Spawn ambient server particles
        if (channelTicks % 3 == 0 && this.level() instanceof ServerLevel sl) {
            spawnServerParticles(sl, center, r, domain);
        }
    }

    private void checkAndDeflectProjectiles(ServerPlayer owner, PlayerMasteryData data, float r) {
        AABB box = this.getBoundingBox().inflate(r);
        List<Projectile> projectiles = this.level().getEntitiesOfClass(Projectile.class, box,
                p -> p.isAlive()
                        && !p.onGround()
                        && !p.horizontalCollision
                        && !p.verticalCollision
                        && p.getOwner() != owner
                        && p.getDeltaMovement().lengthSqr() > 0.15);

        for (Projectile proj : projectiles) {
            if (proj.distanceToSqr(this.position()) > r * r) continue;

            float counterCost = MushokuConfig.WATER_GOD_DOMAIN_COUNTER_MANA_COST.get().floatValue();
            if (!data.consumeMana(counterCost)) {
                finishDome(true);
                return;
            }
            ModGameEvents.syncMana(owner, data);

            Vec3 origPos = this.position();
            Vec3 projPos = proj.position();

            // Flash to projectile
            teleportOwnerInstantly(owner, projPos);

            // Parry visuals & audio
            this.level().playSound(null, projPos.x, projPos.y, projPos.z, SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.5f, 1.3f);
            this.level().playSound(null, projPos.x, projPos.y, projPos.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2f, 1.6f);

            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK, projPos.x, projPos.y, projPos.z, 2, 0.2, 0.2, 0.2, 0.0);
                sl.sendParticles(ParticleTypes.SPLASH, projPos.x, projPos.y, projPos.z, 25, 0.4, 0.4, 0.4, 0.15);
                sl.sendParticles(ParticleTypes.CRIT, projPos.x, projPos.y, projPos.z, 12, 0.3, 0.3, 0.3, 0.1);
            }

            // Deflect or neutralize
            if (proj instanceof AbstractArrow arrow) {
                this.level().playSound(null, projPos.x, projPos.y, projPos.z, SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 1.0f, 1.5f);
                arrow.discard();
            } else if (proj instanceof Fireball || proj instanceof WitherSkull || proj instanceof ShulkerBullet) {
                proj.discard();
            } else {
                proj.setDeltaMovement(proj.getDeltaMovement().scale(-1.2));
            }

            // Flash back to dome center
            teleportOwnerInstantly(owner, origPos);
            counterCooldown = 5;
            break;
        }
    }

    private void checkAndCounterLivingEntities(ServerPlayer owner, PlayerMasteryData data, float r, boolean domain) {
        AABB box = this.getBoundingBox().inflate(r);
        List<LivingEntity> enemies = this.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != owner && e.isAlive() && !e.isAlliedTo(owner) && !(e instanceof NorthGodCloneEntity));

        for (LivingEntity enemy : enemies) {
            if (enemy.distanceToSqr(this.position()) > r * r) continue;

            Vec3 lastPos = lastEnemyPositions.get(enemy.getUUID());
            Vec3 currentPos = enemy.position();
            lastEnemyPositions.put(enemy.getUUID(), currentPos);

            boolean hasMoved = lastPos != null && (currentPos.subtract(lastPos).horizontalDistanceSqr() > 0.0006
                    || enemy.getDeltaMovement().horizontalDistanceSqr() > 0.001);
            boolean isAttacking = enemy.swinging || enemy.hurtTime > 0;

            if (hasMoved || isAttacking) {
                if (domain) {
                    float counterCost = MushokuConfig.WATER_GOD_DOMAIN_COUNTER_MANA_COST.get().floatValue();
                    if (!data.consumeMana(counterCost)) {
                        finishDome(true);
                        return;
                    }
                    ModGameEvents.syncMana(owner, data);
                }

                Vec3 origPos = this.position();
                Vec3 strikePos = enemy.position().add(0, 0.2, 0);

                // Teleport to target
                teleportOwnerInstantly(owner, strikePos);

                // Strike target
                float baseDamage = domain ? MushokuConfig.WATER_GOD_DOMAIN_DAMAGE.get().floatValue()
                        : MushokuConfig.WATER_GOD_TACHINAGI_DAMAGE.get().floatValue();
                float attackAttr = (float) owner.getAttributeValue(Attributes.ATTACK_DAMAGE);
                DamageSource damageSource = owner.damageSources().playerAttack(owner);
                enemy.hurt(damageSource, baseDamage + attackAttr);

                // Audio and Visuals
                this.level().playSound(null, strikePos.x, strikePos.y, strikePos.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.5f, 1.3f);
                this.level().playSound(null, strikePos.x, strikePos.y, strikePos.z, SoundEvents.TRIDENT_RIPTIDE_2, SoundSource.PLAYERS, 1.2f, 1.5f);

                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SWEEP_ATTACK, enemy.getX(), enemy.getY() + enemy.getBbHeight() / 2.0, enemy.getZ(), 3, 0.3, 0.3, 0.3, 0.0);
                    sl.sendParticles(ParticleTypes.SPLASH, enemy.getX(), enemy.getY() + enemy.getBbHeight() / 2.0, enemy.getZ(), 25, 0.5, 0.5, 0.5, 0.2);
                    sl.sendParticles(ParticleTypes.CRIT, enemy.getX(), enemy.getY() + enemy.getBbHeight() / 2.0, enemy.getZ(), 15, 0.4, 0.4, 0.4, 0.15);
                }

                // Flash back to dome center
                teleportOwnerInstantly(owner, origPos);

                if (!domain) {
                    int c = getCharges() - 1;
                    setCharges(c);
                    NetworkManager.sendToPlayer(owner, new SyncWaterGodDomePacket(true, c, false, r, origPos.x, origPos.y, origPos.z));

                    if (c <= 0) {
                        finishDome(true);
                        return;
                    }
                }

                counterCooldown = domain ? 6 : 9;
                break;
            }
        }
    }

    private void teleportOwnerInstantly(ServerPlayer owner, Vec3 pos) {
        owner.teleportTo(pos.x, pos.y, pos.z);
    }

    public void finishDome(boolean applyCooldown) {
        if (!this.isAlive()) return;

        ServerPlayer owner = getOwner();
        if (owner != null) {
            Vec3 center = this.position();
            NetworkManager.sendToPlayer(owner, new SyncWaterGodDomePacket(false, 0, isDomain(), getRadius(), center.x, center.y, center.z));

            if (applyCooldown && owner.getMainHandItem().getItem() instanceof SwordItem sword) {
                int cdTicks = isDomain() ? MushokuConfig.WATER_GOD_DOMAIN_COOLDOWN_TICKS.get()
                        : MushokuConfig.WATER_GOD_TACHINAGI_COOLDOWN_TICKS.get();
                owner.getCooldowns().addCooldown(sword, cdTicks);
                PlayerMasteryData data = PlayerMasteryProvider.get(owner);
                if (data != null) {
                    data.setItemCooldownEnd(BuiltInRegistries.ITEM.getKey(sword), System.currentTimeMillis() + (long) cdTicks * 50L);
                }
            }

            // Water dissipation burst sound and particles
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1.4f, 1.2f);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.0, this.getZ(), 40, 1.0, 0.5, 1.0, 0.2);
                sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 15, 0.8, 0.1, 0.8, 0.05);
            }
        }

        this.discard();
    }

    private void spawnServerParticles(ServerLevel sl, Vec3 center, float r, boolean domain) {
        int points = domain ? 32 : 24;
        double step = (2.0 * Math.PI) / points;
        for (int i = 0; i < points; i += 2) {
            double angle = i * step + (channelTicks * 0.05);
            double px = center.x + r * Math.cos(angle);
            double pz = center.z + r * Math.sin(angle);
            sl.sendParticles(ParticleTypes.SPLASH, px, center.y + 0.1, pz, 1, 0.02, 0.02, 0.02, 0.01);
            if (domain && i % 4 == 0) {
                sl.sendParticles(ParticleTypes.FALLING_WATER, px, center.y + 1.5, pz, 1, 0.05, 0.2, 0.05, 0.02);
            }
        }
    }

    private void spawnClientVisuals() {
        float r = getRadius();
        Vec3 center = this.position();

        // Perimeter water vapor & splashes
        for (int i = 0; i < 2; i++) {
            double angle = Math.random() * Math.PI * 2.0;
            double px = center.x + r * Math.cos(angle);
            double pz = center.z + r * Math.sin(angle);
            this.level().addParticle(ParticleTypes.SPLASH, px, center.y + 0.05, pz, 0, 0.04, 0);
        }

        // Ambient rising water bubbles / falling droplets inside dome
        double inAngle = Math.random() * Math.PI * 2.0;
        double inDist = Math.random() * (r * 0.85);
        double ix = center.x + inDist * Math.cos(inAngle);
        double iz = center.z + inDist * Math.sin(inAngle);
        this.level().addParticle(ParticleTypes.FALLING_WATER, ix, center.y + 1.5, iz, 0, -0.02, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Radius")) setRadius(tag.getFloat("Radius"));
        if (tag.contains("IsDomain")) setIsDomain(tag.getBoolean("IsDomain"));
        if (tag.contains("Charges")) setCharges(tag.getInt("Charges"));
        if (tag.hasUUID("OwnerUUID")) setOwnerUUID(tag.getUUID("OwnerUUID"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Radius", getRadius());
        tag.putBoolean("IsDomain", isDomain());
        tag.putInt("Charges", getCharges());
        getOwnerUUID().ifPresent(uuid -> tag.putUUID("OwnerUUID", uuid));
    }

    public void setOwnerUUID(UUID uuid) {
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(uuid));
    }
}
