package com.mushokucraft.magic;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.MasteryCalculator;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.init.ModSpells;
import com.mushokucraft.magic.Spell;
import com.mushokucraft.network.LearnSpellResultPacket;
import com.mushokucraft.network.LearnSpellSyncPacket;
import com.mushokucraft.network.QteTriggerPacket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import dev.architectury.networking.NetworkManager;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;

public class LearningManager {
    private static final Map<UUID, ActiveLearning> learningTasks = new HashMap<UUID, ActiveLearning>();

    public static void register() {
        TickEvent.PLAYER_POST.register((player2) -> {
            ServerPlayer player;
            UUID uuid;
            ActiveLearning cast;
            if (player2 instanceof ServerPlayer && (cast = learningTasks.get(uuid = (player = (ServerPlayer)player2).getUUID())) != null) {
                if (player.isRemoved() || !player.isAlive()) {
                    learningTasks.remove(uuid);
                    com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, cast.spellId, 0, false);
                    return;
                }
                boolean immune = com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(player);
                if (immune) {
                    cast.forceFizzle = false;
                    cast.fizzleTick = -1;
                    cast.qteTriggerTicks.clear();
                    cast.isQteWaiting = false;
                }
                if (cast.isQteWaiting) {
                    return;
                }
                if (!immune && !cast.qteTriggerTicks.isEmpty() && cast.remainingTicks <= cast.qteTriggerTicks.get(cast.qteTriggerTicks.size() - 1)) {
                    cast.qteTriggerTicks.remove(cast.qteTriggerTicks.size() - 1);
                    cast.isQteWaiting = true;
                    String letters = "abcdefghijklmnopqrstuvwxyz";
                    String randomKey = String.valueOf(letters.charAt((int)(Math.random() * (double)letters.length())));
                    Spell spell = ModSpells.SPELLS.get(cast.spellId);
                    PlayerMasteryData mastery = (PlayerMasteryData)PlayerMasteryProvider.get(player);
                    float schoolMastery = mastery.getSchoolMastery(spell.getSchool());
                    float speedModifier = MasteryCalculator.calculateQteSpeedModifier(schoolMastery, spell.getRank().getTier());
                    if (spell.getSchool() == MagicSchool.BARRIER) {
                        speedModifier *= MushokuConfig.BARRIER_LEARNING_QTE_SPEED_MULT.get().floatValue();
                    }
                    float targetSizeModifier = MasteryCalculator.calculateQteTargetSize(spell.getRank().getTier());
                    float perfectMultiplier = 0.4f * MasteryCalculator.calculateQteSizeModifier(schoolMastery);
                    int qteMode = spell.getRank().getTier() >= SpellRank.KING.getTier() ? 1 : 0;
                    float dbdZoneStart = qteMode == 1 ? (float) (0.75 + Math.random() * 3.6) : 0.0f;
                    NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new QteTriggerPacket(randomKey, speedModifier, targetSizeModifier, perfectMultiplier, qteMode, dbdZoneStart));
                    return;
                }
                --cast.remainingTicks;
                if ((!immune && cast.forceFizzle) || cast.remainingTicks <= 0) {
                    boolean finalSuccess;
                    learningTasks.remove(uuid);
                    player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                    Spell spell = ModSpells.SPELLS.get(cast.spellId);
                    if (spell == null) {
                        return;
                    }
                    finalSuccess = cast.success && (immune || !cast.forceFizzle);
                    if (finalSuccess) {
                        PlayerMasteryData mastery = (PlayerMasteryData)PlayerMasteryProvider.get(player);
                        float masteryGain = cast.spellId.getPath().equals("air_cushion")
                                ? 0.01f
                                : (spell.getSchool() == MagicSchool.BARRIER
                                        ? MushokuConfig.BARRIER_LEARNING_MASTERY_GAIN.get().floatValue()
                                        : MushokuConfig.LEARNING_MASTERY_GAIN.get().floatValue());
                        mastery.addSpellMastery(cast.spellId, masteryGain);
                        com.mushokucraft.event.ModGameEvents.syncMastery(player, mastery);
                        if (spell.getRank() == SpellRank.KING && !player.isCreative()) {
                            consumeKingScroll(player, cast.spellId);
                        }
                        if (spell.getProjectileFactory() != null) {
                            Projectile projectile = spell.getProjectileFactory().create(player.level(), player);
                            Vec3 look = player.getLookAngle();
                            projectile.shoot(look.x, look.y, look.z, spell.getBaseSpeed(), spell.getBaseInaccuracy());
                            player.level().addFreshEntity((Entity)projectile);
                        }
                    }
                    NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new LearnSpellResultPacket(finalSuccess, cast.spellId));
                    com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, cast.spellId, 0, false);
                }
            }
        });

        PlayerEvent.PLAYER_QUIT.register((player) -> {
            ActiveLearning task = learningTasks.remove(player.getUUID());
            if (task != null && player instanceof ServerPlayer sp) {
                com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(sp, task.spellId, 0, false);
            }
        });
    }

    public static boolean hasActiveLearning(UUID uuid) {
        return learningTasks.containsKey(uuid);
    }

    private static void consumeKingScroll(ServerPlayer player, ResourceLocation spellId) {
        for (net.minecraft.world.InteractionHand hand : net.minecraft.world.InteractionHand.values()) {
            net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof com.mushokucraft.item.KingSpellScrollItem scroll && scroll.getSpellId().equals(spellId)) {
                stack.shrink(1);
                return;
            }
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof com.mushokucraft.item.KingSpellScrollItem scroll && scroll.getSpellId().equals(spellId)) {
                stack.shrink(1);
                return;
            }
        }
    }

    public static void cancelLearning(ServerPlayer player) {
        ActiveLearning task = learningTasks.remove(player.getUUID());
        if (task != null) {
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new LearnSpellResultPacket(false, task.spellId));
            com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, task.spellId, 0, false);
        }
    }

    public static void handleQteResult(ServerPlayer player, int result) {
        ActiveLearning cast = learningTasks.get(player.getUUID());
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
                    Spell spell = ModSpells.SPELLS.get(cast.spellId);
                    if (!cast.spellId.getPath().equals("air_cushion")) {
                        float tierPenalty = MasteryCalculator.calculateTierPenalty(spell, mastery);
                        double baseChance = MushokuConfig.LEARNING_SUCCESS_BASE_CHANCE.get();
                        if (spell.getSchool() == MagicSchool.BARRIER) {
                            baseChance *= MushokuConfig.BARRIER_LEARNING_CHANCE_MULT.get();
                        }
                        double successChance = Math.max(0.0, baseChance - tierPenalty);
                        LearningManager.scheduleNextFizzle(cast, successChance);
                    }
                }
            }
        }
    }

    private static void scheduleNextFizzle(ActiveLearning cast, double successChance) {
        if (cast.player != null && com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(cast.player)) {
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

    public static void startLearning(ServerPlayer player, ResourceLocation spellId) {
        if (learningTasks.containsKey(player.getUUID())) {
            return;
        }
        int castDurationTicks;
        Spell spell = ModSpells.SPELLS.get(spellId);
        if (spell == null) {
            return;
        }
        PlayerMasteryData mastery = (PlayerMasteryData)PlayerMasteryProvider.get(player);
        float cost = spell.getEffectiveManaCost(mastery);
        if (!mastery.consumeMana(cost)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.not_enough_mana"), true);
            return;
        }
        ManaProgressionManager.applySpellManaGrowth(player, mastery, cost, spell);
        boolean success = true;
        boolean immune = com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(player);
        float castReduction = com.mushokucraft.accessory.AccessoryHelper.getCastTimeReduction(player);
        int activeTicks = castDurationTicks = Math.max(5, (int)(spell.getBaseCastTimeTicks() * (1.0f - castReduction)));
        ArrayList<Integer> qteTicks = new ArrayList<Integer>();
        ActiveLearning castTask = new ActiveLearning(player, spellId, success, activeTicks, -1, qteTicks);
        learningTasks.put(player.getUUID(), castTask);
        if (immune) {
            castTask.forceFizzle = false;
            castTask.fizzleTick = -1;
            castTask.qteTriggerTicks.clear();
        } else {
            if (spellId.getPath().equals("air_cushion")) {
                qteTicks.add(Math.max(4, (int) (activeTicks * 0.22f)));
                qteTicks.add(Math.max(8, (int) (activeTicks * 0.45f)));
                qteTicks.add(Math.max(12, (int) (activeTicks * 0.68f)));
                qteTicks.add(Math.max(16, (int) (activeTicks * 0.90f)));
                Collections.sort(qteTicks);
                castTask.fizzleTick = activeTicks - qteTicks.get(qteTicks.size() - 1);
            } else if (spell.getRank().getTier() >= SpellRank.KING.getTier()) {
                // King-tier learning ALWAYS requires multiple Dual-QTE checks
                qteTicks.add(Math.max(10, (int) (activeTicks * 0.14f)));
                qteTicks.add(Math.max(20, (int) (activeTicks * 0.34f)));
                qteTicks.add(Math.max(30, (int) (activeTicks * 0.56f)));
                qteTicks.add(Math.max(40, (int) (activeTicks * 0.78f)));
                Collections.sort(qteTicks);
                castTask.fizzleTick = activeTicks - qteTicks.get(qteTicks.size() - 1);
            } else {
                float tierPenalty = MasteryCalculator.calculateTierPenalty(spell, mastery);
                double baseChance = MushokuConfig.LEARNING_SUCCESS_BASE_CHANCE.get();
                if (spell.getSchool() == MagicSchool.BARRIER) {
                    baseChance *= MushokuConfig.BARRIER_LEARNING_CHANCE_MULT.get();
                }
                double successChance = Math.max(0.0, baseChance - tierPenalty);
                LearningManager.scheduleNextFizzle(castTask, successChance);
            }
        }
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, activeTicks + 10, 1, false, false, true));
        NetworkManager.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new LearnSpellSyncPacket(spellId, activeTicks, immune ? -1 : castTask.fizzleTick));
        com.mushokucraft.network.SyncRemoteCastPacket.broadcastAround(player, spellId, activeTicks, true);
    }

    private static class ActiveLearning {
        final ServerPlayer player;
        final ResourceLocation spellId;
        final boolean success;
        final int totalTicks;
        int remainingTicks;
        int fizzleTick;
        final List<Integer> qteTriggerTicks;
        boolean isQteWaiting = false;
        boolean forceFizzle = false;

        ActiveLearning(ServerPlayer player, ResourceLocation spellId, boolean success, int totalTicks, int fizzleTick, List<Integer> qteTriggerTicks) {
            this.player = player;
            this.spellId = spellId;
            this.success = success;
            this.totalTicks = totalTicks;
            this.remainingTicks = totalTicks;
            this.fizzleTick = fizzleTick;
            this.qteTriggerTicks = qteTriggerTicks;
        }
    }
}
