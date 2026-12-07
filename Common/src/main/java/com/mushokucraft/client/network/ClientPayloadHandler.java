package com.mushokucraft.client.network;

import com.mushokucraft.client.gui.MasteryOverlay;
import com.mushokucraft.client.hud.ManaHudManager;
import com.mushokucraft.client.input.ClientCastState;
import com.mushokucraft.client.input.CombatInputHandler;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.init.ModSpells;
import com.mushokucraft.item.IMagicBook;
import com.mushokucraft.magic.Spell;
import com.mushokucraft.network.CastEndedPacket;
import com.mushokucraft.network.CastStartedPacket;
import com.mushokucraft.network.LearnSpellResultPacket;
import com.mushokucraft.network.LearnSpellSyncPacket;
import com.mushokucraft.network.MasteryGainedPacket;
import com.mushokucraft.network.QteTriggerPacket;
import com.mushokucraft.network.SyncManaPacket;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import dev.architectury.networking.NetworkManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ClientPayloadHandler {
    private static CameraType previousLearningCameraType = null;

    public static void restoreLearningCamera() {
        if (previousLearningCameraType != null) {
            Minecraft.getInstance().options.setCameraType(previousLearningCameraType);
            previousLearningCameraType = null;
        }
    }

    public static void handleCastStarted(CastStartedPacket packet) {
        ClientCastState.startCast(packet.spellId(), packet.castTimeTicks(), packet.fizzleTick(), false);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            triggerHeldBookCastAnimation(mc.player);
            String anim = CombatInputHandler.resolveCastAnimation(mc.player, packet.spellId(), false);
            CombatInputHandler.startPlayerAnimation(anim);
        }
    }

    public static void handleCastEnded(CastEndedPacket packet) {
        if (packet.reason() == CastEndedPacket.REASON_SUCCESS) {
            ClientCastState.isCasting = false;
            ClientCastState.isQteActive = false;
            ClientCastState.hasFizzled = false;
            ClientCastState.fadeOutTimer = 40;
            ClientCastState.stopAnimations();
        } else if (packet.reason() == CastEndedPacket.REASON_FIZZLE) {
            ClientCastState.triggerFizzle();
        } else {
            ClientCastState.cancelAll();
        }
    }

    public static void handleLearnSpellSync(LearnSpellSyncPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (previousLearningCameraType == null) {
            previousLearningCameraType = mc.options.getCameraType();
        }
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (mc.player != null) {
            Spell spell = ModSpells.SPELLS.get(packet.spellId());
            if (spell != null) {
                ClientCastState.startCast(spell.getId(), packet.castTimeTicks(), packet.fizzleTick(), true);
            }
            triggerHeldBookCastAnimation(mc.player);
            String anim = CombatInputHandler.resolveCastAnimation(mc.player, packet.spellId(), true);
            CombatInputHandler.startPlayerAnimation(anim);
        }
    }

    public static void handleSyncRemoteCast(com.mushokucraft.network.SyncRemoteCastPacket packet) {
        com.mushokucraft.client.render.RemoteCastTracker.update(packet.playerUuid(), packet.spellId(), packet.totalTicks(), packet.active());
    }

    public static void triggerHeldBookCastAnimation(Player player) {
        for (net.minecraft.world.InteractionHand hand : net.minecraft.world.InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof IMagicBook book) {
                book.triggerCastAnimation(player, stack);
            } else if (stack.getItem() instanceof com.mushokucraft.staff.StaffItem staff) {
                staff.triggerCastAnimation(player, stack);
            }
        }
    }

    public static void stopHeldBookCastAnimation(Player player) {
        for (net.minecraft.world.InteractionHand hand : net.minecraft.world.InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof com.mushokucraft.item.MagicBookItem animatable) {
                long id = software.bernie.geckolib.animatable.GeoItem.getId(stack);
                animatable.triggerAnim(player, id, "controller", "idle");
            } else if (stack.getItem() instanceof com.mushokucraft.staff.StaffItem staff) {
                long id = software.bernie.geckolib.animatable.GeoItem.getId(stack);
                staff.triggerAnim(player, id, "controller", "idle");
            }
        }
    }

    public static void handleMasteryGained(MasteryGainedPacket packet) {
        MasteryOverlay.showMasteryGain(packet.amount());
    }

    public static void handleQteTrigger(QteTriggerPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(mc.player)) {
            ClientCastState.isQteActive = false;
            ClientCastState.fizzleTick = -1;
            NetworkManager.sendToServer((CustomPacketPayload)new com.mushokucraft.network.QteResultPacket(1, ClientCastState.isLearningCast));
            return;
        }
        ClientCastState.startQte(packet.keyLetter(), packet.speedModifier(), packet.targetSizeModifier(), packet.perfectMultiplier(), packet.qteMode(), packet.dbdZoneStart());
    }

    public static void handleLearnSpellResult(LearnSpellResultPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        restoreLearningCamera();
        if (packet.success()) {
            ClientCastState.isCasting = false;
            ClientCastState.isQteActive = false;
            ClientCastState.hasFizzled = false;
            ClientCastState.fadeOutTimer = 40;
            ClientCastState.stopAnimations();
        } else {
            ClientCastState.triggerFizzle();
        }
        if (mc.player != null) {
            if (packet.success()) {
                PlayerMasteryData mastery = (PlayerMasteryData)PlayerMasteryProvider.get(mc.player);
                Spell spell = ModSpells.SPELLS.get(packet.spellId());
                float gain = packet.spellId().getPath().equals("air_cushion")
                        ? 0.01f
                        : (spell != null && spell.getSchool() == com.mushokucraft.magic.MagicSchool.BARRIER
                                ? com.mushokucraft.config.MushokuConfig.BARRIER_LEARNING_MASTERY_GAIN.get().floatValue()
                                : 0.1f);
                mastery.addSpellMastery(packet.spellId(), gain);
            } else {
                for (net.minecraft.world.InteractionHand hand : net.minecraft.world.InteractionHand.values()) {
                    ItemStack item = mc.player.getItemInHand(hand);
                    if (item.getItem() instanceof IMagicBook book) {
                        book.openLearningScreen();
                        break;
                    }
                }
            }
        }
    }

    public static void handleSyncMana(SyncManaPacket packet) {
        ManaHudManager.ANIMATION_STATE.updateMana(packet.currentMana(), packet.maxMana());
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            PlayerMasteryData data = PlayerMasteryProvider.get(mc.player);
            if (data != null) {
                data.setMaxMana(packet.maxMana());
                data.setMana(packet.currentMana());
            }
        }
    }

    public static void handleSyncFullMastery(com.mushokucraft.network.SyncFullMasteryPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            PlayerMasteryData data = PlayerMasteryProvider.get(mc.player);
            if (data != null) {
                data.deserializeNBT(mc.player.level().registryAccess(), packet.data());
                float effectiveMax = data.getMaxMana() + com.mushokucraft.accessory.AccessoryHelper.getMaxManaBonus(mc.player);
                data.setMaxMana(effectiveMax);
                if (data.getMana() > effectiveMax) {
                    data.setMana(effectiveMax);
                }
                ManaHudManager.ANIMATION_STATE.updateMana(data.getMana(), effectiveMax);
            }
        }
    }

    public static void handleSyncTouki(com.mushokucraft.network.SyncToukiPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            net.minecraft.world.entity.Entity entity = mc.level.getEntity(packet.entityId());
            if (entity instanceof Player player) {
                PlayerMasteryData data = PlayerMasteryProvider.get(player);
                if (data != null) {
                    data.setToukiActive(packet.isActive());
                }
            }
        }
    }

    public static void handleSyncAirCushion(com.mushokucraft.network.SyncAirCushionPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            net.minecraft.world.entity.Entity entity = mc.level.getEntity(packet.entityId());
            if (entity instanceof Player player) {
                PlayerMasteryData data = PlayerMasteryProvider.get(player);
                if (data != null) {
                    data.setAirCushionActive(packet.isActive());
                }
            }
        }
    }

    public static void handleTriggerParry(com.mushokucraft.network.TriggerParryPacket packet) {
        CombatInputHandler.playParryAnimation();
    }

    public static void handleSyncWaterGodDome(com.mushokucraft.network.SyncWaterGodDomePacket packet) {
        com.mushokucraft.client.gui.WaterGodDomeOverlay.updateState(packet);
        if (packet.active()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && !com.mushokucraft.client.render.WaterGodStanceTracker.isLocked()) {
                com.mushokucraft.client.render.WaterGodStanceTracker.startStance(mc.player);
                CombatInputHandler.startPlayerAnimation("water_god_stance");
            }
        } else {
            com.mushokucraft.client.render.WaterGodStanceTracker.stopStance();
        }
    }

    public static void handleDiscoverPlant(com.mushokucraft.network.DiscoverPlantPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            PlayerMasteryData data = PlayerMasteryProvider.get(mc.player);
            if (data != null) {
                data.setDiscoveredTraits(packet.plantId(), packet.traitsMask());
            }
        }
    }

    public static void handleStartBrewing(com.mushokucraft.network.StartBrewingPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            com.mushokucraft.alchemy.plant.HeatLevel[] values = com.mushokucraft.alchemy.plant.HeatLevel.values();
            int idx = Math.max(0, Math.min(packet.heatOrdinal(), values.length - 1));
            mc.setScreen(new com.mushokucraft.client.gui.CauldronBrewingScreen(packet.pos(), values[idx], packet.ingredients()));
        }
    }

    public static void handleSyncCauldronState(com.mushokucraft.network.SyncCauldronStatePacket packet) {
        com.mushokucraft.alchemy.cauldron.ClientCauldronState.update(
                packet.pos(), packet.isRuined(), packet.isBrewed(), packet.color(), packet.remove(), packet.ingredients());
    }
}
