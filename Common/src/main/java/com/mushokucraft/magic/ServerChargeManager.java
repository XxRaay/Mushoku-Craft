package com.mushokucraft.magic;

import com.mushokucraft.combat.SwordStyle;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.dungeon.DungeonProtectionHandler;
import com.mushokucraft.event.ModGameEvents;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.init.ModDamageTypes;
import com.mushokucraft.init.ModSpells;
import com.mushokucraft.magic.ServerCastManager;
import com.mushokucraft.magic.Spell;
import com.mushokucraft.magic.entity.IMagicProjectile;
import com.mushokucraft.network.CastStartedPacket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import com.mushokucraft.entity.NorthGodCloneEntity;
import com.mushokucraft.entity.NorthGodSmokeBombEntity;
import com.mushokucraft.init.ModEffects;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.entity.WaterGodDomeEntity;
import com.mushokucraft.network.SyncWaterGodDomePacket;
import dev.architectury.networking.NetworkManager;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.event.events.common.PlayerEvent;

public class ServerChargeManager {
    private static final Map<UUID, ChargeData> chargingPlayers = new HashMap<UUID, ChargeData>();
    private static final Map<UUID, SilenceData> activeSilences = new HashMap<UUID, SilenceData>();
    private static final Map<UUID, FeintData> activeFeints = new HashMap<UUID, FeintData>();
    public static final Map<UUID, WaterGodDomeEntity> activeWaterDomes = new HashMap<UUID, WaterGodDomeEntity>();
    public static final java.util.Set<UUID> buttonHeldPlayers = new java.util.HashSet<>();

    private static class FeintData {
        int ticksLeft;
        Vec3 forwardDir;

        FeintData(int ticksLeft, Vec3 forwardDir) {
            this.ticksLeft = ticksLeft;
            this.forwardDir = forwardDir;
        }
    }

    public static void register() {
        TickEvent.PLAYER_POST.register((player) -> {
            if (player instanceof ServerPlayer) {
                ChargeData chargeData;
                ServerPlayer player2 = (ServerPlayer)player;

                FeintData feint = activeFeints.get(player2.getUUID());
                if (feint != null) {
                    feint.ticksLeft--;
                    if (tryTriggerFeintHit(player2, feint.forwardDir) || feint.ticksLeft <= 0) {
                        activeFeints.remove(player2.getUUID());
                    } else if (player2.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.WITCH, player2.getX(), player2.getY() + 0.5, player2.getZ(),
                                3, 0.2, 0.2, 0.2, 0.02);
                    }
                }

                SilenceData silence = activeSilences.get(player2.getUUID());
                if (silence != null) {
                    --silence.ticks;
                    if (silence.ticks <= 0) {
                        activeSilences.remove(player2.getUUID());
                        Level level = player2.level();
                        Vec3 look = player2.getLookAngle();
                        DashResult dash = ServerChargeManager.performDash(player2, (Double)MushokuConfig.LONGSWORD_SILENCE_DASH_DISTANCE.get());
                        Vec3 oldEyePos = dash.oldEyePos;
                        Vec3 newEyePos = dash.newEyePos;
                        level.playSound(null, player2.getX(), player2.getY(), player2.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 3.0f, 2.0f);
                        level.playSound(null, oldEyePos.x, oldEyePos.y, oldEyePos.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 2.0f, 1.5f);
                        if (level instanceof ServerLevel) {
                            ServerLevel serverLevel = (ServerLevel)level;
                            double distance = oldEyePos.distanceTo(newEyePos);
                            Vec3 dir = newEyePos.subtract(oldEyePos).normalize();
                            for (double d = 0.0; d <= distance; d += 0.25) {
                                Vec3 pos = oldEyePos.add(dir.scale(d));
                                serverLevel.sendParticles((ParticleOptions)ParticleTypes.SONIC_BOOM, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
                                serverLevel.sendParticles((ParticleOptions)ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 2, 0.1, 0.1, 0.1, 0.0);
                            }
                        }
                        for (LivingEntity target : ServerChargeManager.getEntitiesInDashCylinder(player2, level, oldEyePos, newEyePos, look, (Double)MushokuConfig.LONGSWORD_SILENCE_HITBOX_INFLATE.get(), (Double)MushokuConfig.LONGSWORD_SILENCE_HIT_RADIUS_SQ.get())) {
                            boolean wasAlive = target.isAlive();
                            DamageSource source = new DamageSource((Holder)level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.LONGSWORD_SILENCE), (Entity)player2, (Entity)player2);
                            target.hurt(source, ((Double)MushokuConfig.LONGSWORD_SILENCE_DAMAGE.get()).floatValue());
                            if (!(level instanceof ServerLevel)) continue;
                            ServerLevel serverLevel = (ServerLevel)level;
                            serverLevel.sendParticles((ParticleOptions)ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + (double)target.getBbHeight() / 2.0, target.getZ(), 5, 1.0, 1.0, 1.0, 0.0);
                            if (!wasAlive || !target.isDeadOrDying()) continue;
                            target.setInvisible(true);
                            serverLevel.sendParticles((ParticleOptions)ParticleTypes.END_ROD, target.getX(), target.getY() + (double)target.getBbHeight() / 2.0, target.getZ(), 30, (double)target.getBbWidth(), (double)target.getBbHeight() / 2.0, (double)target.getBbWidth(), 0.1);
                            serverLevel.sendParticles((ParticleOptions)ParticleTypes.POOF, target.getX(), target.getY() + (double)target.getBbHeight() / 2.0, target.getZ(), 10, (double)target.getBbWidth(), (double)target.getBbHeight() / 2.0, (double)target.getBbWidth(), 0.05);
                        }
                    }
                }
                if ((chargeData = chargingPlayers.get(player2.getUUID())) != null) {
                    if (chargeData.entity == null || !chargeData.entity.isAlive() || chargeData.entity.level() != player2.level()) {
                        chargingPlayers.remove(player2.getUUID());
                        return;
                    }
                    Spell spell = ModSpells.SPELLS.get(chargeData.spellId);
                    boolean isChanneled = spell != null && (spell.isChanneled() || chargeData.spellId.getPath().equals("icicle_break") || chargeData.spellId.getPath().equals("flame_pillar"));
                    if (chargeData.ticks < (Integer)MushokuConfig.CHARGE_MAX_TICKS.get() || isChanneled) {
                        PlayerMasteryData data = (PlayerMasteryData)PlayerMasteryProvider.get(player2);
                    if (data.consumeMana(chargeData.maxManaDrainPerTick)) {
                        chargeData.totalManaSpent += chargeData.maxManaDrainPerTick;
                        ++chargeData.ticks;
                        float progress = Math.min(1.0f, (float)chargeData.ticks / (float)((Integer)MushokuConfig.CHARGE_MAX_TICKS.get()).intValue());
                        float newScale = ((Double)MushokuConfig.CHARGE_MIN_SCALE.get()).floatValue() + progress * (((Double)MushokuConfig.CHARGE_MAX_SCALE.get()).floatValue() - ((Double)MushokuConfig.CHARGE_MIN_SCALE.get()).floatValue());
                        Projectile projectile = chargeData.entity;
                        if (projectile instanceof IMagicProjectile) {
                            IMagicProjectile chargeable = (IMagicProjectile)projectile;
                            chargeable.setChargeScale(newScale);
                        }
                        if (chargeData.ticks % 5 == 0) {
                            ModGameEvents.syncMana(player2, data);
                        }
                    } else {
                        ServerChargeManager.releaseCharge(player2);
                        ModGameEvents.syncMana(player2, data);
                    }
                    }
                }
            }
        });

        PlayerEvent.PLAYER_QUIT.register((player) -> {
            chargingPlayers.remove(player.getUUID());
            activeSilences.remove(player.getUUID());
            activeFeints.remove(player.getUUID());
            buttonHeldPlayers.remove(player.getUUID());
            WaterGodDomeEntity dome = activeWaterDomes.remove(player.getUUID());
            if (dome != null && dome.isAlive()) {
                dome.finishDome(false);
            }
        });
    }

    public static boolean isCharging(ServerPlayer player) {
        return chargingPlayers.containsKey(player.getUUID());
    }

    public static void startCharge(ServerPlayer player, ResourceLocation spellId) {
        Spell spell = ModSpells.SPELLS.get(spellId);
        if (spell == null) {
            return;
        }
        PlayerMasteryData data = (PlayerMasteryData)PlayerMasteryProvider.get(player);
        // Sword Arts and Martial Skills are executed directly, not casted magic spells
        if (spell.getSchool() == MagicSchool.SWORD_ARTS || spellId.getPath().equals("longsword_light") || spellId.getPath().equals("longsword_of_silence")) {
            if (spellId.getPath().equals("longsword_light")) {
                ServerChargeManager.handleLongswordLight(player, data, spell.getEffectiveManaCost(data));
            } else if (spellId.getPath().equals("longsword_of_silence")) {
                ServerChargeManager.handleLongswordOfSilence(player, data);
            }
            return;
        }
        if (spellId.getPath().equals("north_god_feint")) {
            ServerChargeManager.handleNorthGodFeint(player, data);
            return;
        }
        if (spellId.getPath().equals("north_god_smoke_clones")) {
            ServerChargeManager.handleNorthGodSmokeClones(player, data);
            return;
        }
        if (spellId.getPath().equals("water_god_tachinagi")) {
            ServerChargeManager.handleWaterGodTachinagi(player, data);
            return;
        }
        if (spellId.getPath().equals("water_god_domain")) {
            ServerChargeManager.handleWaterGodDomain(player, data);
            return;
        }

        buttonHeldPlayers.add(player.getUUID());
        float spellMastery = data.getSpellMastery(spellId);
        if (spellMastery <= 0.0f && !player.isCreative()) {
            buttonHeldPlayers.remove(player.getUUID());
            player.displayClientMessage(Component.translatable("message.mushokucraft.spell_not_unlocked"), true);
            return;
        }
        float discount = com.mushokucraft.accessory.AccessoryHelper.getManaCostDiscount(player);
        if (spellMastery < 1.0f) {
            float manaCost = Math.max(0.0f, spell.getEffectiveManaCost(data) * (1.0f - discount));
            if (data.getMana() < manaCost) {
                player.displayClientMessage(Component.translatable("message.mushokucraft.not_enough_mana"), true);
                return;
            }
            float castReduction = com.mushokucraft.accessory.AccessoryHelper.getCastTimeReduction(player);
            boolean immune = com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(player);
            float castTimeTicks = spell.getCastTime(spellMastery);
            int effectiveCastTime = castTimeTicks > 0 ? Math.max(5, (int)(castTimeTicks * (1.0f - castReduction))) : 0;
            int fizzleTick = -1;
            if (effectiveCastTime > 0) {
                if (!immune) {
                    float fizzleChance = spell.getFizzleChance(spellMastery, data);
                    if (player.getRandom().nextFloat() < fizzleChance) {
                        float fizzlePoint = 0.2f + player.getRandom().nextFloat() * 0.7f;
                        fizzleTick = (int)((float)effectiveCastTime * fizzlePoint);
                    }
                }
                ServerCastManager.startCast(player, spell, effectiveCastTime, fizzleTick);
                NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new CastStartedPacket(spell.getId(), effectiveCastTime, fizzleTick));
            } else {
                ServerChargeManager.handleInstantProjectileCast(player, spell, data, manaCost);
            }
            return;
        }
        if (chargingPlayers.containsKey(player.getUUID())) {
            return;
        }
        float initialCost = Math.max(0.0f, spell.getEffectiveManaCost(data) * (1.0f - discount));
        if (!data.consumeMana(initialCost)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.not_enough_mana"), true);
            return;
        }
        if (spell.getProjectileFactory() == null) {
            if (spell.getSpellAction() != null) {
                spell.getSpellAction().execute(player.level(), player, spell);
            }
            ModGameEvents.syncMana(player, data);
            return;
        }
        Projectile magicProjectile = spell.getProjectileFactory().create(player.level(), player);
        if (magicProjectile instanceof IMagicProjectile) {
            IMagicProjectile chargeable = (IMagicProjectile)magicProjectile;
            chargeable.setCharging(true);
            chargeable.setChargeScale(0.1f);
        }
        if (magicProjectile != null) {
            player.level().addFreshEntity((Entity)magicProjectile);
            float maxManaDrainPerTick = ((Double)MushokuConfig.CHARGE_TOTAL_MANA_DRAIN.get()).floatValue() / (float)((Integer)MushokuConfig.CHARGE_MAX_TICKS.get()).intValue();
            ChargeData chargeData = new ChargeData(spellId, magicProjectile, maxManaDrainPerTick);
            chargeData.totalManaSpent = initialCost;
            chargingPlayers.put(player.getUUID(), chargeData);
            ModGameEvents.syncMana(player, data);
        }
    }

    private static void handleLongswordLight(ServerPlayer player, PlayerMasteryData data, float manaCost) {
        if (data.getActiveStance() != SwordStyle.SWORD_GOD) {
            player.displayClientMessage((Component)Component.translatable((String)"message.mushokucraft.requires_sword_god_stance"), true);
            return;
        }
        if (data.getStanceMastery(SwordStyle.SWORD_GOD) < 0.99f) {
            player.displayClientMessage((Component)Component.translatable((String)"message.mushokucraft.requires_max_mastery"), true);
            return;
        }
        if (!com.mushokucraft.combat.SwordCombatHelper.isSword(player.getMainHandItem())) {
            player.displayClientMessage((Component)Component.translatable((String)"message.mushokucraft.requires_sword"), true);
            return;
        }
        if (player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            return;
        }
        if (!data.consumeMana(manaCost)) {
            player.displayClientMessage((Component)Component.translatable((String)"message.mushokucraft.not_enough_mana"), true);
            return;
        }
        ModGameEvents.syncMana(player, data);
        Level level = player.level();
        Vec3 look = player.getLookAngle();
        DashResult dash = ServerChargeManager.performDash(player, (Double)MushokuConfig.LONGSWORD_LIGHT_DASH_DISTANCE.get());
        Vec3 oldEyePos = dash.oldEyePos;
        Vec3 newEyePos = dash.newEyePos;
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 2.0f, 2.0f);
        level.playSound(null, oldEyePos.x, oldEyePos.y, oldEyePos.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0f, 1.5f);
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            double distance = oldEyePos.distanceTo(newEyePos);
            Vec3 dir = newEyePos.subtract(oldEyePos).normalize();
            for (double d = 0.0; d <= distance; d += 0.25) {
                Vec3 pos = oldEyePos.add(dir.scale(d));
                serverLevel.sendParticles((ParticleOptions)ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
                serverLevel.sendParticles((ParticleOptions)ParticleTypes.FLASH, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        for (LivingEntity target : ServerChargeManager.getEntitiesInDashCylinder(player, level, oldEyePos, newEyePos, look, (Double)MushokuConfig.LONGSWORD_LIGHT_HITBOX_INFLATE.get(), (Double)MushokuConfig.LONGSWORD_LIGHT_HIT_RADIUS_SQ.get())) {
            DamageSource source = new DamageSource((Holder)level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.LONGSWORD_SILENCE), (Entity)player, (Entity)player);
            target.hurt(source, ((Double)MushokuConfig.LONGSWORD_LIGHT_DAMAGE.get()).floatValue());
            if (!(level instanceof ServerLevel)) continue;
            ServerLevel serverLevel = (ServerLevel)level;
            serverLevel.sendParticles((ParticleOptions)ParticleTypes.CRIT, target.getX(), target.getY() + (double)target.getBbHeight() / 2.0, target.getZ(), 20, 0.5, 0.5, 0.5, 0.2);
        }
        player.getCooldowns().addCooldown(player.getMainHandItem().getItem(), ((Integer)MushokuConfig.LONGSWORD_LIGHT_COOLDOWN_TICKS.get()).intValue());
        data.setItemCooldownEnd(BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()), System.currentTimeMillis() + (long)((Integer)MushokuConfig.LONGSWORD_LIGHT_COOLDOWN_TICKS.get()).intValue() * 50L);
    }

    private static void handleLongswordOfSilence(ServerPlayer player, PlayerMasteryData data) {
        if (data.getActiveStance() != SwordStyle.SWORD_GOD) {
            player.displayClientMessage((Component)Component.translatable((String)"message.mushokucraft.requires_sword_god_stance"), true);
            return;
        }
        if (data.getStanceMastery(SwordStyle.SWORD_GOD) < 0.99f) {
            player.displayClientMessage((Component)Component.translatable((String)"message.mushokucraft.requires_max_mastery"), true);
            return;
        }
        if (!data.hasUnlockedLongswordOfSilence()) {
            player.displayClientMessage((Component)Component.translatable((String)"message.mushokucraft.spell_not_unlocked"), true);
            return;
        }
        if (!com.mushokucraft.combat.SwordCombatHelper.isSword(player.getMainHandItem())) {
            player.displayClientMessage((Component)Component.translatable((String)"message.mushokucraft.requires_sword"), true);
            return;
        }
        if (player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            return;
        }
        float silenceCost = data.getMaxMana() * ((Double)MushokuConfig.LONGSWORD_SILENCE_MANA_COST_PERCENT.get()).floatValue();
        if (!data.consumeMana(silenceCost)) {
            player.displayClientMessage((Component)Component.translatable((String)"message.mushokucraft.not_enough_mana"), true);
            return;
        }
        ModGameEvents.syncMana(player, data);
        activeSilences.put(player.getUUID(), new SilenceData((Integer)MushokuConfig.LONGSWORD_SILENCE_CAST_TICKS.get()));
        player.getCooldowns().addCooldown(player.getMainHandItem().getItem(), ((Integer)MushokuConfig.LONGSWORD_SILENCE_COOLDOWN_TICKS.get()).intValue());
        data.setItemCooldownEnd(BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()), System.currentTimeMillis() + (long)((Integer)MushokuConfig.LONGSWORD_SILENCE_COOLDOWN_TICKS.get()).intValue() * 50L);
    }

    private static boolean tryTriggerFeintHit(ServerPlayer player, Vec3 forwardDir) {
        Level level = player.level();
        double triggerRadius = MushokuConfig.NORTH_GOD_FEINT_TRIGGER_RADIUS.get();
        AABB searchBox = player.getBoundingBox().inflate(triggerRadius, 1.2, triggerRadius);
        List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != player && e.isAlive() && !e.isAlliedTo(player) && !(e instanceof NorthGodCloneEntity));

        if (enemies.isEmpty()) {
            return false;
        }

        float dmg = MushokuConfig.NORTH_GOD_FEINT_DAMAGE.get().floatValue();
        DamageSource damageSource = player.damageSources().playerAttack(player);
        for (LivingEntity enemy : enemies) {
            enemy.hurt(damageSource, dmg);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CRIT, enemy.getX(), enemy.getY() + 1.0, enemy.getZ(), 15, 0.3, 0.3, 0.3, 0.2);
            }
        }

        // Backward and upward real physical impulse (NO TELEPORTATION!)
        double backPower = 1.25;
        double upPower = 0.65;
        Vec3 retreatImpulse = forwardDir.scale(-backPower).add(0.0, upPower, 0.0);
        player.setDeltaMovement(retreatImpulse);
        player.hasImpulse = true;
        player.hurtMarked = true;
        player.resetFallDistance();
        player.connection.send(new ClientboundSetEntityMotionPacket(player.getId(), player.getDeltaMovement()));

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 1.2f, 1.3f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.0f, 1.2f);

        // Throw splash potion of poison at the feint impact point
        ThrownPotion potion = new ThrownPotion(level, player);
        potion.setItem(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.STRONG_POISON));
        potion.setPos(player.getX(), player.getEyeY(), player.getZ());
        Vec3 throwDir = forwardDir.scale(1.2).add(0.0, -0.2, 0.0);
        potion.shoot(throwDir.x, throwDir.y, throwDir.z, 0.85f, 1.0f);
        level.addFreshEntity(potion);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 1.0f, 1.0f);

        return true;
    }

    private static void handleNorthGodFeint(ServerPlayer player, PlayerMasteryData data) {
        if (data.getActiveStance() != SwordStyle.NORTH_GOD) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_north_god_stance"), true);
            return;
        }
        if (data.getStanceMastery(SwordStyle.NORTH_GOD) < 0.99f) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_north_god_mastery"), true);
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof SwordItem)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_sword"), true);
            return;
        }
        if (player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            return;
        }
        float manaCost = MushokuConfig.NORTH_GOD_FEINT_MANA_COST.get().floatValue();
        if (!data.consumeMana(manaCost)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.not_enough_mana"), true);
            return;
        }
        ModGameEvents.syncMana(player, data);

        Level level = player.level();
        Vec3 look = player.getLookAngle();
        Vec3 forwardDir = new Vec3(look.x, 0.0, look.z).normalize();
        if (forwardDir.lengthSqr() < 1.0E-4) {
            forwardDir = new Vec3(0, 0, 1);
        }

        // 1. Forward leap/lunge with real physical momentum (NO TELEPORTATION)
        double lungePower = 1.75;
        Vec3 lungeImpulse = forwardDir.scale(lungePower).add(0.0, 0.22, 0.0);
        player.setDeltaMovement(lungeImpulse);
        player.hasImpulse = true;
        player.hurtMarked = true;
        player.resetFallDistance();
        player.connection.send(new ClientboundSetEntityMotionPacket(player.getId(), player.getDeltaMovement()));

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2f, 1.4f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.8f, 1.6f);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 1.0, player.getZ(),
                    1, 0.0, 0.0, 0.0, 0.0);
            serverLevel.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 0.8, player.getZ(),
                    12, 0.3, 0.3, 0.3, 0.05);
        }

        // 2. If enemy already within trigger range, feint immediately; otherwise track for 8 ticks during momentum
        if (!tryTriggerFeintHit(player, forwardDir)) {
            activeFeints.put(player.getUUID(), new FeintData(8, forwardDir));
        }

        int cd = MushokuConfig.NORTH_GOD_FEINT_COOLDOWN_TICKS.get();
        player.getCooldowns().addCooldown(player.getMainHandItem().getItem(), cd);
        data.setItemCooldownEnd(BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()),
                System.currentTimeMillis() + (long) cd * 50L);
    }

    private static void handleNorthGodSmokeClones(ServerPlayer player, PlayerMasteryData data) {
        if (data.getActiveStance() != SwordStyle.NORTH_GOD) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_north_god_stance"), true);
            return;
        }
        if (!data.hasUnlockedNorthGodSmokeClones()) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.spell_not_unlocked"), true);
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof SwordItem)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_sword"), true);
            return;
        }
        if (player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            return;
        }
        float manaCost = MushokuConfig.NORTH_GOD_SMOKE_CLONES_MANA_COST.get().floatValue();
        if (!data.consumeMana(manaCost)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.not_enough_mana"), true);
            return;
        }
        ModGameEvents.syncMana(player, data);

        Level level = player.level();
        Vec3 look = player.getLookAngle();

        // 1. Throw smoke bomb canister forward (~5 blocks)
        NorthGodSmokeBombEntity bomb = new NorthGodSmokeBombEntity(level, player);
        bomb.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
        bomb.shoot(look.x, look.y + 0.1, look.z, 0.85f, 1.0f);
        bomb.setOwner(player);
        level.addFreshEntity(bomb);

        // 2. Explode smoke screen around caster
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    player.getX(), player.getY() + 0.5, player.getZ(), 40, 1.2, 0.8, 1.2, 0.1);
            serverLevel.sendParticles(ParticleTypes.POOF,
                    player.getX(), player.getY() + 0.8, player.getZ(), 20, 0.6, 0.6, 0.6, 0.15);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.2f, 0.8f);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.PLAYERS, 1.2f, 1.0f);
        }

        // 3. Apply 75% camouflage & invisibility buff to caster
        int camoDuration = MushokuConfig.NORTH_GOD_CAMOUFLAGE_DURATION.get();
        player.addEffect(new MobEffectInstance(ModEffects.holder(ModEffects.SHADOW_CAMOUFLAGE), camoDuration, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, camoDuration, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, false, true));

        // 4. Spawn 4 Decoy Clones scattered around caster
        int cloneCount = MushokuConfig.NORTH_GOD_CLONE_COUNT.get();
        double[][] offsets = {
                { 1.8, 0.0,  0.0},
                {-1.8, 0.0,  0.0},
                { 0.0, 0.0,  1.8},
                { 0.0, 0.0, -1.8}
        };
        byte[] behaviors = {
                NorthGodCloneEntity.BEHAVIOR_SPRINT_RUSH,
                NorthGodCloneEntity.BEHAVIOR_STRAFE_DODGE,
                NorthGodCloneEntity.BEHAVIOR_CROUCH_BAIT,
                NorthGodCloneEntity.BEHAVIOR_ERRATIC_ZIGZAG
        };

        for (int i = 0; i < cloneCount; i++) {
            double ox = offsets[i % offsets.length][0];
            double oz = offsets[i % offsets.length][2];
            Vec3 clonePos = player.position().add(ox, 0.0, oz);
            Vec3 dir = new Vec3(ox, 0.0, oz).normalize();

            NorthGodCloneEntity clone = new NorthGodCloneEntity(ModEntities.NORTH_GOD_CLONE.get(), level);
            clone.setPos(clonePos.x, clonePos.y, clonePos.z);
            clone.setOwner(player);
            clone.initFromPlayer(player, behaviors[i % behaviors.length], dir);
            level.addFreshEntity(clone);
        }

        int cd = MushokuConfig.NORTH_GOD_SMOKE_CLONES_COOLDOWN_TICKS.get();
        player.getCooldowns().addCooldown(player.getMainHandItem().getItem(), cd);
        data.setItemCooldownEnd(BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()),
                System.currentTimeMillis() + (long) cd * 50L);
    }

    private static void handleWaterGodTachinagi(ServerPlayer player, PlayerMasteryData data) {
        if (data.getActiveStance() != SwordStyle.WATER_GOD) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_water_god_stance"), true);
            return;
        }
        if (data.getStanceMastery(SwordStyle.WATER_GOD) < 0.99f) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_max_mastery"), true);
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof SwordItem)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_sword"), true);
            return;
        }
        if (player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            return;
        }

        WaterGodDomeEntity existing = activeWaterDomes.remove(player.getUUID());
        if (existing != null && existing.isAlive()) {
            existing.finishDome(false);
        }

        float radius = MushokuConfig.WATER_GOD_TACHINAGI_RADIUS.get().floatValue();
        int parries = MushokuConfig.WATER_GOD_TACHINAGI_PARRIES.get();

        WaterGodDomeEntity dome = new WaterGodDomeEntity(player.level(), player, radius, false, parries);
        player.level().addFreshEntity(dome);
        activeWaterDomes.put(player.getUUID(), dome);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1.2f, 1.0f);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0f, 1.4f);

        NetworkManager.sendToPlayer(player, new SyncWaterGodDomePacket(true, parries, false, radius, player.getX(), player.getY(), player.getZ()));
    }

    private static void handleWaterGodDomain(ServerPlayer player, PlayerMasteryData data) {
        if (data.getActiveStance() != SwordStyle.WATER_GOD) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_water_god_stance"), true);
            return;
        }
        if (!data.hasUnlockedWaterGodDomain()) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.spell_not_unlocked"), true);
            return;
        }
        if (data.getStanceMastery(SwordStyle.WATER_GOD) < 0.99f) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_max_mastery"), true);
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof SwordItem)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.requires_sword"), true);
            return;
        }
        if (player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            return;
        }

        float initialCost = (float) (data.getMaxMana() * MushokuConfig.WATER_GOD_DOMAIN_INITIAL_MANA_PERCENT.get());
        if (data.getMana() < initialCost) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.not_enough_mana"), true);
            return;
        }

        WaterGodDomeEntity existing = activeWaterDomes.remove(player.getUUID());
        if (existing != null && existing.isAlive()) {
            existing.finishDome(false);
        }

        float radius = MushokuConfig.WATER_GOD_DOMAIN_RADIUS.get().floatValue();

        WaterGodDomeEntity dome = new WaterGodDomeEntity(player.level(), player, radius, true, 3);
        player.level().addFreshEntity(dome);
        activeWaterDomes.put(player.getUUID(), dome);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.5f, 1.5f);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_RIPTIDE_1, SoundSource.PLAYERS, 1.3f, 1.1f);

        NetworkManager.sendToPlayer(player, new SyncWaterGodDomePacket(true, 3, true, radius, player.getX(), player.getY(), player.getZ()));
    }

    private static void handleInstantProjectileCast(ServerPlayer player, Spell spell, PlayerMasteryData data, float manaCost) {
        if (data.consumeMana(manaCost)) {
            if (spell.getSpellAction() != null) {
                spell.getSpellAction().execute(player.level(), player, spell);
            } else if (spell.getProjectileFactory() != null) {
                Projectile projectile = spell.getProjectileFactory().create(player.level(), player);
                if (projectile != null) {
                    player.level().addFreshEntity(projectile);
                }
            }
            data.addSpellMastery(spell.getId(), ((Double)MushokuConfig.SPELL_MASTERY_PER_CAST.get()).floatValue());
            float rankMult = spell.getRank() != null ? spell.getRank().getSchoolXpMultiplier() : 1.0f;
            data.addSchoolMastery(spell.getSchool(), ((Double)MushokuConfig.SCHOOL_MASTERY_PER_CAST.get()).floatValue() * rankMult);
            ManaProgressionManager.applySpellManaGrowth(player, data, manaCost, spell);
            ModGameEvents.syncMana(player, data);
            ModGameEvents.syncMastery(player, data);
        }
    }

    public static void releaseCharge(ServerPlayer player) {
        buttonHeldPlayers.remove(player.getUUID());
        WaterGodDomeEntity dome = activeWaterDomes.remove(player.getUUID());
        if (dome != null && dome.isAlive()) {
            dome.finishDome(true);
        }
        ChargeData chargeData = chargingPlayers.remove(player.getUUID());
        if (chargeData != null) {
            ServerChargeManager.fireCharge(player, chargeData);
        }
    }

    public static void cancelCharge(ServerPlayer player) {
        buttonHeldPlayers.remove(player.getUUID());
        WaterGodDomeEntity dome = activeWaterDomes.remove(player.getUUID());
        if (dome != null && dome.isAlive()) {
            dome.finishDome(true);
        }
        ChargeData chargeData = chargingPlayers.remove(player.getUUID());
        if (chargeData != null && chargeData.entity != null) {
            chargeData.entity.discard();
        }
    }

    public static boolean disturbCharge(ServerPlayer player) {
        boolean disrupted = false;
        buttonHeldPlayers.remove(player.getUUID());
        WaterGodDomeEntity dome = activeWaterDomes.remove(player.getUUID());
        if (dome != null && dome.isAlive()) {
            dome.finishDome(false);
            disrupted = true;
        }
        ChargeData chargeData = chargingPlayers.remove(player.getUUID());
        if (chargeData != null) {
            if (chargeData.entity != null) {
                chargeData.entity.discard();
            }
            disrupted = true;
        }
        if (activeSilences.remove(player.getUUID()) != null) {
            disrupted = true;
        }
        if (activeFeints.remove(player.getUUID()) != null) {
            disrupted = true;
        }
        if (disrupted) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.disturbed_magic"), true);
            NetworkManager.sendToPlayer(player, new com.mushokucraft.network.CastEndedPacket(com.mushokucraft.network.CastEndedPacket.REASON_INTERRUPTED));
        }
        return disrupted;
    }

    public static void startChanneledSpell(ServerPlayer player, ResourceLocation spellId) {
        Spell spell = ModSpells.SPELLS.get(spellId);
        if (spell == null || chargingPlayers.containsKey(player.getUUID())) return;
        PlayerMasteryData data = (PlayerMasteryData)PlayerMasteryProvider.get(player);
        Projectile magicProjectile = spell.getProjectileFactory().create(player.level(), player);
        if (magicProjectile instanceof IMagicProjectile) {
            IMagicProjectile chargeable = (IMagicProjectile)magicProjectile;
            chargeable.setCharging(true);
            chargeable.setChargeScale(0.1f);
        }
        if (magicProjectile != null) {
            player.level().addFreshEntity((Entity)magicProjectile);
            float maxManaDrainPerTick = ((Double)MushokuConfig.CHARGE_TOTAL_MANA_DRAIN.get()).floatValue() / (float)((Integer)MushokuConfig.CHARGE_MAX_TICKS.get()).intValue();
            chargingPlayers.put(player.getUUID(), new ChargeData(spellId, magicProjectile, maxManaDrainPerTick));
            ModGameEvents.syncMana(player, data);
        }
    }

    private static void fireCharge(ServerPlayer player, ChargeData chargeData) {
        if (chargeData.entity != null && chargeData.entity.isAlive()) {
            Projectile projectile = chargeData.entity;
            if (projectile instanceof IMagicProjectile) {
                IMagicProjectile chargeable = (IMagicProjectile)projectile;
                chargeable.setCharging(false);
                if (chargeData.ticks < 5) {
                    chargeable.setChargeScale(1.0f);
                }
            }
            float progress = Math.min(1.0f, (float)chargeData.ticks / (float)((Integer)MushokuConfig.CHARGE_MAX_TICKS.get()).intValue());
            float chargeScale = ((Double)MushokuConfig.CHARGE_MIN_SCALE.get()).floatValue() + progress * (((Double)MushokuConfig.CHARGE_MAX_SCALE.get()).floatValue() - ((Double)MushokuConfig.CHARGE_MIN_SCALE.get()).floatValue());
            if (chargeData.ticks < 5) {
                chargeScale = 1.0f;
            }
            Vec3 look = player.getLookAngle();
            String path = chargeData.spellId.getPath();
            if (!path.equals("flame_pillar") && !path.equals("icicle_break") && !path.equals("flashover") && !path.equals("cumulonimbus") && !path.equals("earth_lance") && !path.equals("stone_pillar") && !path.equals("sandstorm") && !path.equals("typhoon") && !path.equals("aegis_ward") && !path.equals("runic_bulwark") && !path.equals("disturb_magic") && !path.equals("sanctuary_dome") && !path.equals("absolute_bastion") && !path.equals("healing") && !path.equals("ex_healing") && !path.equals("high_healing") && !path.equals("saint_healing")) {
                chargeData.entity.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
            }
            Spell spell = ModSpells.SPELLS.get(chargeData.spellId);
            float baseSpeed = spell != null ? spell.getBaseSpeed() : 1.5f;
            float inaccuracy = spell != null ? spell.getBaseInaccuracy() : 1.0f;
            float speedMult = (chargeData.spellId.getPath().equals("rockbullet")) ? chargeScale : 1.0f;
            chargeData.entity.shoot(look.x, look.y, look.z, baseSpeed * speedMult, inaccuracy);
            PlayerMasteryData data = (PlayerMasteryData)PlayerMasteryProvider.get(player);
            if (spell != null) {
                float rankMult = spell.getRank() != null ? spell.getRank().getSchoolXpMultiplier() : 1.0f;
                float spellGain = ((Double)MushokuConfig.SPELL_MASTERY_PER_CAST.get()).floatValue() + (float)chargeData.ticks / (float)((Integer)MushokuConfig.CHARGE_MAX_TICKS.get()).intValue() * ((Double)MushokuConfig.CHARGE_MASTERY_BONUS_SPELL.get()).floatValue();
                float schoolGain = (((Double)MushokuConfig.SCHOOL_MASTERY_PER_CAST.get()).floatValue() + (float)chargeData.ticks / (float)((Integer)MushokuConfig.CHARGE_MAX_TICKS.get()).intValue() * ((Double)MushokuConfig.CHARGE_MASTERY_BONUS_SCHOOL.get()).floatValue()) * rankMult;
                data.addSpellMastery(chargeData.spellId, spellGain);
                data.addSchoolMastery(spell.getSchool(), schoolGain);
                ManaProgressionManager.applySpellManaGrowth(player, data, chargeData.totalManaSpent, spell);
                ModGameEvents.syncMastery(player, data);
            }
        }
    }

    private static DashResult performDash(ServerPlayer player, double distance) {
        Vec3 feet;
        Level level = player.level();
        Vec3 look = player.getLookAngle();
        if (look.y < 0.0 && player.onGround()) {
            look = new Vec3(look.x, 0.0, look.z).normalize();
        }
        Vec3 dashDest = feet = player.position();
        boolean dungeonDash = MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()
                && !player.isCreative()
                && (DungeonProtectionHandler.isProtectedDungeonPos(level, player.blockPosition())
                || DungeonProtectionHandler.isProtectedDungeonPos(level, BlockPos.containing(feet.add(look.scale(distance * 0.5))))
                || DungeonProtectionHandler.isProtectedDungeonPos(level, BlockPos.containing(feet.add(look.scale(distance)))));
        if (dungeonDash) {
            Vec3 eyeOffset = player.getEyePosition().subtract(feet);
            Vec3 waistOffset = new Vec3(0.0, 0.75, 0.0);
            Vec3 prevFeet = feet;
            for (double d = 0.25; d <= distance; d += 0.25) {
                Vec3 testPos = feet.add(look.scale(d));
                HitResult eyeHit = level.clip(new ClipContext(
                        prevFeet.add(eyeOffset), testPos.add(eyeOffset),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                if (eyeHit.getType() != HitResult.Type.MISS) {
                    break;
                }
                HitResult waistHit = level.clip(new ClipContext(
                        prevFeet.add(waistOffset), testPos.add(waistOffset),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                if (waistHit.getType() != HitResult.Type.MISS) {
                    break;
                }
                AABB testBox = player.getBoundingBox().move(testPos.subtract(feet));
                if (!level.noCollision((Entity)player, testBox)) {
                    break;
                }
                dashDest = testPos;
                prevFeet = testPos;
            }
        } else {
            for (double d = distance; d > 0.0; d -= 0.25) {
                Vec3 testPos = feet.add(look.scale(d));
                AABB testBox = player.getBoundingBox().move(testPos.subtract(feet)).move(0.0, 0.6, 0.0);
                if (!level.noCollision((Entity)player, testBox)) continue;
                dashDest = testPos;
                break;
            }
        }
        Vec3 oldEyePos = player.getEyePosition();
        player.teleportTo(dashDest.x, dashDest.y, dashDest.z);
        player.resetFallDistance();
        return new DashResult(oldEyePos, player.getEyePosition());
    }

    private static List<LivingEntity> getEntitiesInDashCylinder(ServerPlayer player, Level level, Vec3 oldEyePos, Vec3 newEyePos, Vec3 look, double hitBoxInflate, double hitRadiusSq) {
        AABB boundingBox = new AABB(oldEyePos, newEyePos).inflate(hitBoxInflate);
        List<LivingEntity> rawEntities = level.getEntitiesOfClass(LivingEntity.class, boundingBox, e -> e != player && e.isAlive());
        ArrayList<LivingEntity> hitEntities = new ArrayList<LivingEntity>();
        for (LivingEntity target : rawEntities) {
            Vec3 proj;
            Vec3 targetPos = target.position().add(0.0, (double)target.getBbHeight() / 2.0, 0.0);
            double dot = targetPos.subtract(oldEyePos).dot(look);
            if (!(dot > 0.0) || !(dot < oldEyePos.distanceTo(newEyePos) + 1.0) || !((proj = oldEyePos.add(look.scale(dot))).distanceToSqr(targetPos) < hitRadiusSq)) continue;
            hitEntities.add(target);
        }
        return hitEntities;
    }

    private static class ChargeData {
        final ResourceLocation spellId;
        final Projectile entity;
        final float maxManaDrainPerTick;
        int ticks = 0;
        float totalManaSpent = 0.0f;

        ChargeData(ResourceLocation spellId, Projectile entity, float maxManaDrainPerTick) {
            this.spellId = spellId;
            this.entity = entity;
            this.maxManaDrainPerTick = maxManaDrainPerTick;
        }
    }

    private static class DashResult {
        public final Vec3 oldEyePos;
        public final Vec3 newEyePos;

        public DashResult(Vec3 oldEyePos, Vec3 newEyePos) {
            this.oldEyePos = oldEyePos;
            this.newEyePos = newEyePos;
        }
    }

    private static class SilenceData {
        int ticks;

        SilenceData(int ticks) {
            this.ticks = ticks;
        }
    }
}
