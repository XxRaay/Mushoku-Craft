package com.mushokucraft.magic;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.MasteryCalculator;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.event.ModGameEvents;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.magic.Spell;
import com.mushokucraft.network.CastEndedPacket;
import com.mushokucraft.network.QteTriggerPacket;
import com.mushokucraft.network.SyncManaPacket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import dev.architectury.networking.NetworkManager;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.event.events.common.PlayerEvent;

public class ServerCastManager {
    private static final Map<UUID, ActiveCast> activeCasts = new HashMap<UUID, ActiveCast>();
    public static final Map<UUID, net.minecraft.world.phys.Vec3> lockedTargetPositions = new HashMap<>();

    public static void register() {
        TickEvent.SERVER_POST.register((server) -> {
            Iterator<Map.Entry<UUID, ActiveCast>> iterator = activeCasts.entrySet().iterator();
            while (iterator.hasNext()) {
                PlayerMasteryData data;
                ActiveCast cast = iterator.next().getValue();
                ServerPlayer player = cast.player;
                if (player.isRemoved() || !player.isAlive()) {
                    com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, cast.spell.getId(), 0, false);
                    iterator.remove();
                    continue;
                }
                boolean immune = com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(player);
                if (immune) {
                    cast.forceFizzle = false;
                    cast.fizzleTick = -1;
                    cast.qteTriggerTicks.clear();
                    cast.isQteWaiting = false;
                }
                if (cast.isQteWaiting) continue;
                --cast.remainingTicks;
                if (!immune && !cast.qteTriggerTicks.isEmpty() && cast.remainingTicks <= cast.qteTriggerTicks.get(cast.qteTriggerTicks.size() - 1)) {
                    cast.qteTriggerTicks.remove(cast.qteTriggerTicks.size() - 1);
                    cast.isQteWaiting = true;
                    String letters = "abcdefghijklmnopqrstuvwxyz";
                    String randomKey = String.valueOf(letters.charAt((int)(Math.random() * (double)letters.length())));
                    PlayerMasteryData mastery = (PlayerMasteryData)PlayerMasteryProvider.get(player);
                    float schoolMastery = mastery.getSchoolMastery(cast.spell.getSchool());
                    float speedModifier = MasteryCalculator.calculateQteSpeedModifier(schoolMastery, cast.spell.getRank().getTier());
                    float targetSizeModifier = MasteryCalculator.calculateQteTargetSize(cast.spell.getRank().getTier());
                    float perfectMultiplier = 0.4f * MasteryCalculator.calculateQteSizeModifier(schoolMastery);
                    int qteMode = cast.spell.getRank().getTier() >= SpellRank.KING.getTier() ? 1 : 0;
                    float dbdZoneStart = qteMode == 1 ? (float) (0.75 + Math.random() * 3.6) : 0.0f;
                    NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new QteTriggerPacket(randomKey, speedModifier, targetSizeModifier, perfectMultiplier, qteMode, dbdZoneStart));
                    continue;
                }
                if (!immune && (cast.forceFizzle || cast.fizzleTick > 0 && cast.totalTicks - cast.remainingTicks >= cast.fizzleTick)) {
                    data = (PlayerMasteryData)PlayerMasteryProvider.get(player);
                    float baseCost = cast.spell.getEffectiveManaCost(data);
                    float discount = com.mushokucraft.accessory.AccessoryHelper.getManaCostDiscount(player);
                    float fizzleCost = Math.max(0.0f, baseCost * (1.0f - discount));
                    data.consumeMana(fizzleCost);
                    ManaProgressionManager.applySpellManaGrowth(player, data, fizzleCost * MushokuConfig.FIZZLE_MANA_GROWTH_MULT.get().floatValue(), cast.spell);
                    ModGameEvents.syncMana(player, data);
                    player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                    NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new CastEndedPacket(CastEndedPacket.REASON_FIZZLE));
                    com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, cast.spell.getId(), 0, false);
                    iterator.remove();
                    continue;
                }
                if (cast.remainingTicks > 0) continue;
                data = (PlayerMasteryData)PlayerMasteryProvider.get(player);
                float baseCost = cast.spell.getEffectiveManaCost(data);
                float discount = com.mushokucraft.accessory.AccessoryHelper.getManaCostDiscount(player);
                float manaCost = Math.max(0.0f, baseCost * (1.0f - discount));
                if (data.consumeMana(manaCost)) {
                    if (cast.spell.getSpellAction() != null) {
                        cast.spell.getSpellAction().execute(player.level(), player, cast.spell);
                    }
                    data.addSpellMastery(cast.spell.getId(), ((Double)MushokuConfig.SPELL_MASTERY_PER_CAST.get()).floatValue());
                    float rankMult = cast.spell.getRank() != null ? cast.spell.getRank().getSchoolXpMultiplier() : 1.0f;
                    data.addSchoolMastery(cast.spell.getSchool(), ((Double)MushokuConfig.SCHOOL_MASTERY_PER_CAST.get()).floatValue() * rankMult);
                    ManaProgressionManager.applySpellManaGrowth(player, data, manaCost, cast.spell);
                    ModGameEvents.syncMana(player, data);
                    ModGameEvents.syncMastery(player, data);
                }
                player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new CastEndedPacket(CastEndedPacket.REASON_SUCCESS));
                com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, cast.spell.getId(), 0, false);
                iterator.remove();
            }
        });

        PlayerEvent.PLAYER_QUIT.register((player) -> {
            ActiveCast cast = activeCasts.remove(player.getUUID());
            if (cast != null && player instanceof ServerPlayer sp) {
                com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(sp, cast.spell.getId(), 0, false);
            }
            lockedTargetPositions.remove(player.getUUID());
        });
    }

    public static boolean hasActiveCast(UUID playerUUID) {
        return activeCasts.containsKey(playerUUID);
    }

    public static boolean cancelCast(ServerPlayer player) {
        ActiveCast cast = activeCasts.remove(player.getUUID());
        if (cast != null) {
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new CastEndedPacket(CastEndedPacket.REASON_CANCELLED));
            com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, cast.spell.getId(), 0, false);
            return true;
        }
        return false;
    }

    public static boolean interruptCast(ServerPlayer player, net.minecraft.world.damagesource.DamageSource source, float damage) {
        ActiveCast cast = activeCasts.remove(player.getUUID());
        if (cast != null) {
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.PLAYERS, 1.2f, 0.8f);
            if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 15, 0.3, 0.3, 0.3, 0.05);
            }
            PlayerMasteryData data = (PlayerMasteryData)PlayerMasteryProvider.get(player);
            if (data != null) {
                float baseCost = cast.spell.getEffectiveManaCost(data);
                float penaltyCost = baseCost * 0.5f; // Consume partial mana on interruption
                data.consumeMana(penaltyCost);
                ModGameEvents.syncMana(player, data);
            }
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.mushokucraft.cast_interrupted"), true);
            NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new CastEndedPacket(CastEndedPacket.REASON_INTERRUPTED));
            com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, cast.spell.getId(), 0, false);
            return true;
        }
        return false;
    }

    public static boolean disturbCast(ServerPlayer player, net.minecraft.world.entity.Entity disruptor) {
        ActiveCast cast = activeCasts.remove(player.getUUID());
        if (cast != null) {
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), net.minecraft.sounds.SoundEvents.AMETHYST_CLUSTER_BREAK, net.minecraft.sounds.SoundSource.PLAYERS, 1.3f, 0.75f);
            if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.4, 0.4, 0.4, 0.1);
            }
            PlayerMasteryData data = (PlayerMasteryData)PlayerMasteryProvider.get(player);
            if (data != null) {
                float baseCost = cast.spell.getEffectiveManaCost(data);
                data.consumeMana(baseCost * 0.75f);
                ModGameEvents.syncMana(player, data);
            }
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.mushokucraft.disturbed_magic"), true);
            NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new CastEndedPacket(CastEndedPacket.REASON_INTERRUPTED));
            com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, cast.spell.getId(), 0, false);
            return true;
        }
        return false;
    }

    public static void startCast(ServerPlayer player, Spell spell, int castTime, int fizzleTick) {
        boolean immune = com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(player);
        int effectiveCastTime = castTime;
        int effectiveFizzleTick = (!immune && fizzleTick > 0) ? fizzleTick : -1;

        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, effectiveCastTime + 10, 1, false, false, true));
        
        if (spell.getId().getPath().equals("icicle_break")) {
            net.minecraft.world.phys.Vec3 eyePos = player.getEyePosition();
            net.minecraft.world.phys.Vec3 look = player.getLookAngle();
            net.minecraft.world.phys.Vec3 endPos = eyePos.add(look.scale(7.0));
            net.minecraft.world.phys.HitResult result = player.level().clip(new net.minecraft.world.level.ClipContext(eyePos, endPos, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
            net.minecraft.world.phys.Vec3 hitPos = result.getLocation();
            net.minecraft.world.phys.HitResult groundResult = player.level().clip(new net.minecraft.world.level.ClipContext(hitPos, hitPos.add(0, -64, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
            lockedTargetPositions.put(player.getUUID(), groundResult.getLocation());
        }

        PlayerMasteryData mastery = (PlayerMasteryData)PlayerMasteryProvider.get(player);
        float spellMastery = mastery.getSpellMastery(spell.getId());
        ArrayList<Integer> qteTicks = new ArrayList<Integer>();
        if (!immune && spell.getRank().getTier() >= SpellRank.KING.getTier() && spellMastery < 1.0f && effectiveCastTime >= 40) {
            // King-tier casting ALWAYS triggers multiple Dual-QTEs until Silent Casting (100% mastery)
            int count = spellMastery < 0.5f ? 3 : 2;
            for (int i = 1; i <= count; i++) {
                float frac = (float) i / (count + 1);
                qteTicks.add(Math.max(5, (int) (effectiveCastTime * frac)));
            }
            Collections.sort(qteTicks);
        } else if (!immune && effectiveFizzleTick > 0) {
            qteTicks.add(effectiveCastTime - effectiveFizzleTick);
        }
        ActiveCast cast = new ActiveCast(player, spell, effectiveCastTime, effectiveFizzleTick, qteTicks);
        if (immune) {
            cast.forceFizzle = false;
            cast.fizzleTick = -1;
            cast.qteTriggerTicks.clear();
        }
        activeCasts.put(player.getUUID(), cast);
        com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, spell.getId(), effectiveCastTime, true);
        if (!immune) {
            float schoolMastery = mastery.getSchoolMastery(spell.getSchool());
            double successChance = MasteryCalculator.calculateSpellSuccessChance(spellMastery, schoolMastery);
            successChance = Math.max(0.0, successChance - MasteryCalculator.calculateTierPenalty(spell, mastery));
            ServerCastManager.scheduleNextFizzle(cast, successChance);
        }
    }

    public static void handleQteResult(ServerPlayer player, int result) {
        ActiveCast cast = activeCasts.get(player.getUUID());
        if (cast != null && cast.isQteWaiting) {
            cast.isQteWaiting = false;
            boolean immune = com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(player);
            if (result == 0 && !immune) {
                cast.remainingTicks = cast.totalTicks - cast.fizzleTick;
                if (cast.fizzleTick <= 0) {
                    cast.remainingTicks = 0;
                }
                cast.forceFizzle = true;
            } else {
                cast.fizzleTick = -1;
                cast.forceFizzle = false;
                if (result == 2) {
                    cast.remainingTicks = Math.max(0, cast.remainingTicks - (Integer)MushokuConfig.QTE_PERFECT_TIME_BONUS_TICKS.get());
                }
                if (!immune) {
                    PlayerMasteryData mastery = (PlayerMasteryData)PlayerMasteryProvider.get(player);
                    float spellMastery = mastery.getSpellMastery(cast.spell.getId());
                    double successChance = 1.0 - (double)cast.spell.getFizzleChance(spellMastery, mastery);
                    ServerCastManager.scheduleNextFizzle(cast, successChance);
                }
            }
        }
    }

    private static void scheduleNextFizzle(ActiveCast cast, double successChance) {
        if (com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(cast.player)) {
            cast.fizzleTick = -1;
            cast.forceFizzle = false;
            cast.qteTriggerTicks.clear();
            return;
        }

        boolean success = Math.random() < successChance;
        if (!success && cast.remainingTicks > 5) {
            int ticksFromNow;
            if (successChance <= 0.0) {
                // 100% fizzle -> QTE "on every letter" (very fast, 2-5 ticks)
                ticksFromNow = 2 + (int)(Math.random() * 4.0);
            } else if (successChance < 0.21) {
                // > 79% fizzle -> QTE "on every word" (fast, 10-20 ticks)
                ticksFromNow = 10 + (int)(Math.random() * 11.0);
            } else {
                // Normal
                int maxDelay = Math.max(1, cast.remainingTicks - 20);
                ticksFromNow = 15 + (int)(Math.random() * (double)Math.min(40, maxDelay));
            }
            
            ticksFromNow = Math.min(ticksFromNow, cast.remainingTicks - 1);
            
            cast.fizzleTick = cast.totalTicks - cast.remainingTicks + ticksFromNow;
            cast.qteTriggerTicks.add(cast.remainingTicks - ticksFromNow);
            Collections.sort(cast.qteTriggerTicks);
        } else {
            cast.fizzleTick = -1;
        }
    }

    private static class ActiveCast {
        final ServerPlayer player;
        final Spell spell;
        final int totalTicks;
        int remainingTicks;
        int fizzleTick;
        final List<Integer> qteTriggerTicks;
        boolean isQteWaiting = false;
        boolean forceFizzle = false;

        ActiveCast(ServerPlayer player, Spell spell, int castTime, int fizzleTick, List<Integer> qteTriggerTicks) {
            this.player = player;
            this.spell = spell;
            this.totalTicks = castTime;
            this.remainingTicks = castTime;
            this.fizzleTick = fizzleTick;
            this.qteTriggerTicks = qteTriggerTicks;
        }
    }
}
